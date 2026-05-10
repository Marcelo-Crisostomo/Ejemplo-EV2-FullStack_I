package cl.duoc.vientosur.inyeccion.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * CLIENTE HTTP - TelemetriaClient
 *
 * Encapsula las llamadas HTTP que ms-inyeccion hace hacia ms-telemetria.
 * Es la implementacion practica del PATRON CLIENTE HTTP en microservicios.
 *
 * POR QUE UN CLIENTE DEDICADO:
 *  - El Service NO usa WebClient directamente; usa este wrapper. Asi:
 *      1) El Service queda limpio de detalles HTTP (URIs, codigos de estado).
 *      2) Si manana cambia el endpoint o el formato de respuesta de
 *         ms-telemetria, solo se modifica esta clase.
 *      3) Se centraliza el manejo de errores de red en un solo lugar.
 *
 * @Component:
 *  - Marca esta clase como bean de Spring para que pueda ser inyectada
 *    por constructor en InyeccionService.
 *
 * INYECCION DEL WebClient:
 *  - El bean "telemetriaWebClient" se define en WebClientConfig (URL base,
 *    timeouts, basic auth). Aqui lo recibimos ya listo para usar.
 *
 * MANEJO DE ERRORES:
 *  - .retrieve() lanza WebClientResponseException si ms-telemetria responde
 *    con 4xx o 5xx, y otras excepciones (timeout, connection refused) si la
 *    red falla.
 *  - El try/catch generico convierte CUALQUIER fallo en List.of() (lista
 *    vacia) y loguea el error. Esta es una estrategia de FALLBACK:
 *      * Si ms-telemetria esta caido o demora mas de 5s, esta llamada
 *        retorna lista vacia en lugar de propagar la excepcion.
 *      * Quien decide que hacer con la lista vacia es el Service: en este
 *        caso interpreta "sin telemetria" -> rechaza la inyeccion (R1).
 *      * Asi un fallo de un MS no se traduce en HTTP 500 al cliente final,
 *        sino en un mensaje de negocio claro (HTTP 422 con explicacion R1).
 *
 * .block():
 *  - WebClient es REACTIVO (devuelve Mono<T>). Como aqui trabajamos con
 *    Spring MVC tradicional (bloqueante), llamamos .block() para esperar
 *    el resultado y obtener un List<Object> sincrono.
 *  - En un MS totalmente reactivo (Spring WebFlux) NO se usaria block().
 */
@Component
public class TelemetriaClient {

    private static final Logger log = LoggerFactory.getLogger(TelemetriaClient.class);

    private final WebClient telemetriaWebClient;

    /**
     * El nombre del parametro coincide con el nombre del bean definido en
     * WebClientConfig.telemetriaWebClient(), por eso Spring lo inyecta correctamente.
     */
    public TelemetriaClient(WebClient telemetriaWebClient) { this.telemetriaWebClient = telemetriaWebClient; }

    /**
     * Llama a ms-telemetria para obtener las lecturas de un generador.
     *
     * Endpoint consumido: GET http://ms-telemetria/api/v1/telemetria/generador/{id}
     *
     * @param generadorId id del generador a consultar.
     * @return lista de lecturas (Object porque es generico) o lista vacia
     *         si la llamada falla por cualquier motivo (red, timeout, 4xx, 5xx).
     */
    @SuppressWarnings("unchecked")
    public List<Object> obtenerLecturasGenerador(Long generadorId) {
        try {
            log.info("WebClient -> ms-telemetria GET /api/v1/telemetria/generador/{}", generadorId);
            return telemetriaWebClient.get()
                    // .uri(...) construye el path; el placeholder {id} se reemplaza con generadorId.
                    .uri("/api/v1/telemetria/generador/{id}", generadorId)
                    // .retrieve() ejecuta la peticion y prepara la respuesta.
                    // Lanza WebClientResponseException ante respuestas 4xx/5xx.
                    .retrieve()
                    // .bodyToMono(List.class) convierte el body JSON a una lista.
                    .bodyToMono(List.class)
                    // .block() convierte el flujo reactivo en una llamada bloqueante.
                    .block();
        } catch (Exception ex) {
            // FALLBACK: ante cualquier error (timeout, ms caido, 5xx, parseo),
            // logueamos el problema y devolvemos lista vacia. El Service
            // decidira que hacer (en este caso, lanzar R1 -> 422).
            log.error("Error consumiendo ms-telemetria: {}", ex.getMessage());
            return List.of();
        }
    }
}
