package cl.duoc.vientosur.mantencion.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * CLIENT - TecnicosClient (REGLA DE NEGOCIO R5)
 *
 * Es el "puente" entre ms-mantencion y ms-tecnicos. Su unica
 * responsabilidad es traducir la operacion del dominio "es este
 * tecnico apto para trabajar en este tipo de planta?" en una llamada
 * HTTP al ms-tecnicos.
 *
 * REGLA DE NEGOCIO R5 - TECNICO CERTIFICADO POR TIPO DE PLANTA:
 *  Cada tecnico tiene una o mas certificaciones (EOLICA, FOTOVOLTAICA,
 *  HIDROELECTRICA) y cada certificacion tiene una fecha de vigencia.
 *  Solo tecnicos CERTIFICADOS y VIGENTES para el tipo especifico de
 *  planta pueden ser asignados a una orden de mantencion. Si no es
 *  elegible, se aborta la creacion de la orden con HTTP 422.
 *
 * ENDPOINT INVOCADO:
 *  GET /api/v1/tecnicos/{tecnicoId}/elegibilidad/{tipoPlanta}
 *
 * RESPUESTA ESPERADA (Map JSON):
 *  {
 *    "elegible": true|false,
 *    "motivo": "certificacion vencida" | "no certificado" | ...
 *  }
 *
 * PATRON: CLIENTE HTTP (Service Client / API Client)
 *  - Encapsula todo lo relacionado a la comunicacion remota: URLs,
 *    serializacion JSON, headers, manejo de errores HTTP, timeouts.
 *  - El MantencionService NO sabe que hay HTTP por debajo: solo
 *    pregunta verificarElegibilidad() y obtiene un Map.
 *  - Esto facilita los tests (se puede mockear este cliente) y
 *    permite cambiar el transporte (REST -> gRPC) sin tocar el Service.
 *
 * ANOTACION @Component:
 *  - Generico para "Spring, instancia esta clase y registrala como bean".
 *  - Equivalente a @Service pero semanticamente decimos: "esto no es
 *    logica de negocio, es infraestructura de comunicacion".
 *
 * USO DE .block():
 *  - WebClient es ASINCRONO: devuelve un Mono<T>.
 *  - .block() convierte la operacion a SINCRONA (espera el resultado).
 *  - Aqui lo necesitamos porque MantencionService.crear() debe saber
 *    si el tecnico es elegible ANTES de continuar con R3 y R2.
 *
 * MANEJO DE ERRORES:
 *  - Cualquier excepcion (timeout, conexion rechazada, error 5xx,
 *    DNS) devuelve null. El Service trata null como "ms-tecnicos no
 *    disponible" y lanza BusinessException -> 422.
 *  - Esto se llama "FALLAR ELEGANTE": no rompemos al usuario por un
 *    problema en otro MS; le damos un mensaje claro.
 */
@Component
public class TecnicosClient {

    private static final Logger log = LoggerFactory.getLogger(TecnicosClient.class);

    private final WebClient tecnicosWebClient;

    // Inyeccion por constructor del WebClient definido en WebClientConfig.
    // Spring resuelve por nombre de variable cual de los tres WebClients
    // del MS le corresponde a este client.
    public TecnicosClient(WebClient tecnicosWebClient) { this.tecnicosWebClient = tecnicosWebClient; }

    /**
     * Verifica si el tecnico esta certificado y vigente para el
     * tipoPlanta indicado. Es el corazon de la regla R5.
     *
     * @param tecnicoId  id del tecnico a validar.
     * @param tipoPlanta EOLICA | FOTOVOLTAICA | HIDROELECTRICA.
     * @return Map con {elegible: bool, motivo: string} o null si
     *         ms-tecnicos no responde o falla.
     *
     * @SuppressWarnings("unchecked"):
     *  - bodyToMono(Map.class) devuelve Mono<Map> sin generics. El
     *    compilador marca un warning de tipo crudo. Lo silenciamos
     *    porque en runtime el contenido es siempre String -> Object
     *    (es JSON deserializado).
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> verificarElegibilidad(Long tecnicoId, String tipoPlanta) {
        try {
            log.info("WebClient -> ms-tecnicos GET /api/v1/tecnicos/{}/elegibilidad/{}", tecnicoId, tipoPlanta);
            return tecnicosWebClient.get()
                    // .uri con dos placeholders: Spring sustituye {id} por
                    // tecnicoId y {tipo} por tipoPlanta encodeandolos de
                    // forma segura (escape de caracteres URL).
                    .uri("/api/v1/tecnicos/{id}/elegibilidad/{tipo}", tecnicoId, tipoPlanta)
                    .retrieve()             // dispara la peticion HTTP.
                    .bodyToMono(Map.class)  // deserializa el JSON a Map<String,Object>.
                    .block();               // ejecucion sincrona: espera la respuesta.
        } catch (Exception ex) {
            // Captura TODO: timeout, conexion rechazada, 4xx, 5xx, DNS.
            // Devolvemos null para que el Service lo trate como
            // "ms-tecnicos no disponible" -> BusinessException 422.
            log.error("Error consumiendo ms-tecnicos: {}", ex.getMessage());
            return null;
        }
    }
}
