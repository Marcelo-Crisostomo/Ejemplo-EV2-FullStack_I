package cl.duoc.vientosur.telemetria.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * CLIENT - GeneradoresClient
 *
 * PATRON "CLIENTE HTTP" PARA COMUNICACION INTER-MS.
 *
 * Esta clase representa, desde el lado del CONSUMIDOR (ms-telemetria),
 * la API de OTRO microservicio (ms-generadores). Es decir: encapsula
 * los detalles de "como hablar con ms-generadores" para que el resto del
 * codigo pueda invocar sus operaciones como si fuera un servicio local.
 *
 * VENTAJAS DE TENER UN CLIENT DEDICADO:
 *  1. Aislamiento: si ms-generadores cambia su URL, su contrato o su auth,
 *     solo hay que modificar esta clase. El Service no se entera.
 *  2. Reuso: si varias partes de ms-telemetria necesitan llamar a
 *     ms-generadores, todas usan el mismo Client en lugar de duplicar
 *     la logica de invocacion HTTP.
 *  3. Manejo unificado de errores: cada Client decide como reaccionar a
 *     fallos (devolver null, lanzar excepcion, retry, etc.) y el resto del
 *     codigo no necesita saberlo.
 *  4. Facilita los tests: se puede mockear el Client en lugar del WebClient.
 *
 * RELACION CON WebClientConfig:
 *  - WebClientConfig fabrica el bean "generadoresWebClient" con baseUrl,
 *    timeouts y auth ya configurados.
 *  - Esta clase recibe ese bean por inyeccion y solo se preocupa de los
 *    paths relativos y los verbos HTTP a usar.
 *
 * USO DE .block():
 *  - WebClient es reactivo (no-bloqueante) por defecto: devuelve Mono.
 *  - Como nuestro Service no es reactivo (es codigo tradicional sincrono),
 *    llamamos .block() para esperar la respuesta y devolverla como objeto
 *    normal. Es lo unico que hace falta para integrar WebClient en un
 *    flujo bloqueante clasico.
 *  - .block() es seguro aqui porque NO estamos dentro de un hilo reactivo
 *    (Spring MVC clasico, no WebFlux).
 */
@Component
public class GeneradoresClient {

    private static final Logger log = LoggerFactory.getLogger(GeneradoresClient.class);

    // El WebClient con baseUrl=http://localhost:8082 inyectado desde WebClientConfig.
    private final WebClient generadoresWebClient;

    public GeneradoresClient(WebClient generadoresWebClient) {
        this.generadoresWebClient = generadoresWebClient;
    }

    /**
     * Consulta GET /api/v1/generadores/{id} en ms-generadores.
     *
     * Devuelve un Map con los datos del generador (id, nombre, estado, etc.)
     * o null si la llamada falla. Usamos Map<String,Object> en vez de un
     * DTO tipado para mantener este MS desacoplado del esquema interno
     * de ms-generadores: solo nos interesan algunos campos.
     *
     * MANEJO DE ERRORES:
     *  - Cualquier excepcion (timeout, conexion rechazada, 404, 500 del
     *    otro MS) se captura y se loguea, devolviendo null.
     *  - El Service decide como interpretar el null (en este MS, lo trata
     *    como "generador no existe" -> BusinessException).
     *  - Esto es una forma simple de "circuit breaker" manual: aislamos
     *    nuestros fallos del estado del otro MS.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerGenerador(Long generadorId) {
        try {
            log.info("WebClient -> ms-generadores GET /api/v1/generadores/{}", generadorId);
            return generadoresWebClient.get()
                    // Path relativo (el baseUrl ya esta en el WebClient).
                    .uri("/api/v1/generadores/{id}", generadorId)
                    // retrieve() = "ejecuta y dame el body si todo va bien".
                    .retrieve()
                    // Convierte el JSON de respuesta a Map<String, Object>.
                    .bodyToMono(Map.class)
                    // .block() espera la respuesta sincronamente.
                    .block();
        } catch (Exception ex) {
            log.error("Error consumiendo ms-generadores: {}", ex.getMessage());
            return null;
        }
    }

    /**
     * Llamada PATCH /api/v1/generadores/{id}/estado?estado=INCOMUNICACION
     * para marcar a un generador como sin comunicacion.
     *
     * Usado por la regla R1 del Service: cuando se detecta que faltan
     * lecturas, se considera que el generador esta incomunicado.
     *
     * NOTA: si esta llamada falla, NO interrumpimos el flujo de R1
     * (solo logueamos warning). Disenamos esto asi porque el efecto
     * principal de R1 (registrar bloques faltantes y emitir alerta)
     * ya ocurrio. La comunicacion entre MS no debe romper la operacion
     * cuando uno esta caido.
     */
    public void marcarIncomunicacion(Long generadorId) {
        try {
            log.info("WebClient -> ms-generadores PATCH estado INCOMUNICACION id={}", generadorId);
            generadoresWebClient.patch()
                    // Construimos la URI con UriBuilder para agregar el query param "estado".
                    .uri(uriBuilder -> uriBuilder.path("/api/v1/generadores/{id}/estado")
                            .queryParam("estado", "INCOMUNICACION").build(generadorId))
                    .retrieve()
                    // Esta operacion no devuelve cuerpo util, asi que esperamos Void.
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception ex) {
            log.warn("No se pudo marcar generador {} en INCOMUNICACION: {}", generadorId, ex.getMessage());
        }
    }
}
