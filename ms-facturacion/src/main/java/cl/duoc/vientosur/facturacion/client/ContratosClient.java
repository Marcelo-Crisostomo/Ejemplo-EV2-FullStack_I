package cl.duoc.vientosur.facturacion.client;

import cl.duoc.vientosur.facturacion.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

/**
 * CLIENT - ContratosClient
 *
 * Es el "puente" entre ms-facturacion y ms-contratos. Encapsula TODA la
 * comunicacion HTTP con el otro MS para que el FacturacionService no se
 * preocupe de URLs, headers, JSON, ni manejo de errores HTTP.
 *
 * RESPONSABILIDADES (asociadas a la regla R4):
 *  1. obtenerContrato(id): GET /api/v1/contratos/{id}
 *      - Trae los datos del contrato (estado, precio, cliente, saldo).
 *      - Si el contrato no existe o ms-contratos cae, devuelve null.
 *        El Service decide que hacer con eso (lanzar BusinessException).
 *
 *  2. registrarConsumo(id, mwh): PATCH /api/v1/contratos/{id}/consumo
 *      - Pide a ms-contratos que descuente esos MWh del saldo del PPA.
 *      - ESTE ES EL ENFORCEMENT REAL DE R4: ms-contratos valida que el
 *        consumo no supere el saldo y, si lo hace, responde 422 con el
 *        saldo disponible en el body.
 *      - Cuando llega un 4xx, el cliente lanza BusinessException con el
 *        mensaje de ms-contratos para que llegue al usuario via 422.
 *
 * POR QUE LA VALIDACION DE R4 VIVE EN ms-contratos Y NO AQUI:
 *  - ms-contratos es el "single source of truth" del estado del PPA: el
 *    conoce su saldo en tiempo real y es responsable de mantenerlo
 *    consistente.
 *  - Si replicaramos la validacion en ms-facturacion, dos llamadas
 *    concurrentes podrian validar al mismo tiempo y emitir dos facturas
 *    que en conjunto excedan el saldo (TOCTOU - time-of-check vs
 *    time-of-use).
 *  - Centralizar R4 en ms-contratos garantiza que la validacion y el
 *    descuento ocurran ATOMICAMENTE en el MS duenio del dato.
 *
 * @Component:
 *  - Spring instancia esta clase y la registra como bean.
 *  - Se inyecta en el FacturacionService por constructor.
 *
 * USO DE .block():
 *  - WebClient devuelve Mono<T> (asincrono). .block() lo convierte en
 *    sincrono. Lo usamos porque el Service necesita la respuesta antes
 *    de continuar (no se puede emitir factura sin haber validado consumo).
 */
@Component
public class ContratosClient {

    private static final Logger log = LoggerFactory.getLogger(ContratosClient.class);

    private final WebClient contratosWebClient;

    // Inyeccion por constructor del WebClient configurado en WebClientConfig.
    public ContratosClient(WebClient contratosWebClient) { this.contratosWebClient = contratosWebClient; }

    /**
     * Llama a GET http://ms-contratos/api/v1/contratos/{id}.
     *
     * RETORNO:
     *  - Map<String, Object> con los campos del contrato si todo va bien
     *    (estado, precioMwh, numeroContrato, clienteNombre, energiaTotal,
     *    energiaConsumida, saldo, etc.).
     *  - null si ms-contratos respondio con error (4xx/5xx) o no respondio.
     *
     * El Service interpreta null como "contrato inexistente o MS caido"
     * y lanza BusinessException -> 422 al cliente final.
     *
     * Por simplicidad academica usamos Map en vez de un POJO (ContratoDto
     * local). En produccion conviene definir un DTO propio aqui para
     * tener un contrato explicito y desacoplado del modelo del otro MS.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerContrato(Long contratoId) {
        try {
            log.info("WebClient -> ms-contratos GET /api/v1/contratos/{}", contratoId);
            return contratosWebClient.get()
                    // El placeholder {id} se sustituye de forma segura por contratoId.
                    .uri("/api/v1/contratos/{id}", contratoId)
                    .retrieve()             // dispara la peticion.
                    .bodyToMono(Map.class)  // deserializa el body JSON a Map<String,Object>.
                    .block();               // sincrono: espera la respuesta.
        } catch (WebClientResponseException ex) {
            // El servidor remoto respondio pero con error 4xx o 5xx.
            // Caso tipico: 404 cuando el contrato no existe.
            log.warn("ms-contratos respondio {}: {}", ex.getStatusCode(), ex.getMessage());
            return null;
        } catch (Exception ex) {
            // Errores de transporte (timeout, conexion rechazada, DNS, etc.).
            // ms-contratos ni siquiera respondio.
            log.error("Error consumiendo ms-contratos: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Llama a PATCH /api/v1/contratos/{id}/consumo?mwhConsumidos={mwh}.
     *
     * AQUI SE APLICA R4. Este endpoint en ms-contratos:
     *  - Verifica que el consumo solicitado NO supere el saldo disponible.
     *  - Si cabe: descuenta del saldo y responde 200 con el contrato actualizado.
     *  - Si excede: responde 422 con el saldo disponible en el body.
     *
     * MANEJO DE ERRORES:
     *  - .onStatus(4xx, ...): si ms-contratos devuelve 4xx (incluyendo el
     *    422 de R4 violada), se lee el body y se lanza BusinessException
     *    con el mensaje de ms-contratos. El GlobalExceptionHandler lo
     *    traducira a 422 para el cliente final.
     *  - try/catch BusinessException: la dejamos pasar (re-throw) para
     *    que el flujo del Service la reciba.
     *  - try/catch Exception: errores de red (timeout, conexion). Aqui SI
     *    transformamos en BusinessException porque "no podemos validar
     *    R4 con ms-contratos caido" -> mejor no emitir la factura.
     *
     * IMPORTANTE: este metodo NO solo valida, tambien REGISTRA el consumo
     * en ms-contratos. Es decir, en cuanto retorna OK, el saldo del
     * contrato YA esta descontado. Esto es deliberado: hace la operacion
     * atomica desde el punto de vista del facturador.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> registrarConsumo(Long contratoId, Double mwh) {
        try {
            log.info("WebClient -> ms-contratos PATCH /{}/consumo {} MWh", contratoId, mwh);
            return contratosWebClient.patch()
                    // URI con queryParam dinamico mediante el builder.
                    .uri(uri -> uri.path("/api/v1/contratos/{id}/consumo")
                            .queryParam("mwhConsumidos", mwh).build(contratoId))
                    .retrieve()
                    // Si ms-contratos responde 4xx (ej. R4 violada -> 422),
                    // leemos el body y lanzamos BusinessException con el detalle.
                    .onStatus(HttpStatusCode::is4xxClientError, resp ->
                            resp.bodyToMono(Map.class).map(body ->
                                    new BusinessException("ms-contratos rechazo el consumo: " + body)))
                    .bodyToMono(Map.class)
                    .block();
        } catch (BusinessException be) {
            // Re-lanzamos tal cual: el FacturacionService la propagara y
            // el GlobalExceptionHandler la traducira a 422.
            throw be;
        } catch (Exception ex) {
            // Errores de transporte: ms-contratos no respondio. No podemos
            // arriesgarnos a emitir factura sin haber descontado el saldo,
            // asi que abortamos con BusinessException -> 422.
            log.error("Error consumiendo ms-contratos: {}", ex.getMessage());
            throw new BusinessException("ms-contratos no disponible: " + ex.getMessage());
        }
    }
}
