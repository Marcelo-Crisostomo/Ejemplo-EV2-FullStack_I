package cl.duoc.vientosur.reportes.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * CLIENT - TelemetriaClient
 *
 * Es el "PUENTE" entre ms-reportes y ms-telemetria. Representa la API del
 * MS de telemetria desde la perspectiva del consumidor (este MS).
 *
 * RESPONSABILIDAD UNICA:
 *  Encapsular la comunicacion HTTP con ms-telemetria. El ReporteService
 *  no sabe que es HTTP, ni JSON, ni en que puerto vive el otro MS:
 *  simplemente le pide a este cliente "dame las lecturas" y obtiene una
 *  lista. Esto facilita los tests (se mockea el cliente) y permite
 *  cambiar el transporte (REST -> gRPC -> mensajeria) sin tocar el Service.
 *
 * POR QUE HAY 3 CLIENTES SEPARADOS (Telemetria, Inyeccion, Contratos):
 *  Aplicamos el principio de RESPONSABILIDAD UNICA (Single Responsibility):
 *  un cliente por cada MS al que se le habla. Beneficios:
 *      - Cada cliente puede evolucionar independientemente (cambios de
 *        contrato en uno no afectan a los demas).
 *      - Los logs son mas claros: cada cliente loguea su propio MS.
 *      - Los tests son mas simples: se mockea solo el cliente afectado.
 *      - El mapa de dependencias del MS queda explicito (3 clientes = 3 MS).
 *
 * GRACEFUL DEGRADATION:
 *  Cualquier excepcion (timeout, conexion rechazada, error 5xx) se atrapa
 *  y se devuelve List.of() vacia en lugar de propagar la excepcion.
 *  Razon: si ms-telemetria esta caido, NO debe romperse la generacion del
 *  reporte; el reporte se genera con totalLecturasTelemetria=0 y se loguea
 *  el ERROR para alerta operativa. Esto es CRITICO para un MS consolidador.
 *
 * @Component:
 *  Genericamente "Spring, instancia esta clase y registrala como bean".
 *  Se prefiere a @Service porque semanticamente esta clase es
 *  infraestructura de comunicacion, no logica de negocio.
 */
@Component
public class TelemetriaClient {
    private static final Logger log = LoggerFactory.getLogger(TelemetriaClient.class);
    // WebClient con baseUrl=http://localhost:8083 (configurado en WebClientConfig).
    private final WebClient telemetriaWebClient;
    // Inyeccion por constructor: Spring resuelve el bean por nombre del
    // parametro (telemetriaWebClient) que coincide con el @Bean en WebClientConfig.
    public TelemetriaClient(WebClient telemetriaWebClient) { this.telemetriaWebClient = telemetriaWebClient; }

    /**
     * Llama a GET http://ms-telemetria/api/v1/telemetria y devuelve todas
     * las lecturas registradas en el sistema.
     *
     * SUMA AL REPORTE:
     *  El ReporteService usa el size() de esta lista como KPI
     *  "totalLecturasTelemetria" en el reporte consolidado.
     *
     * .block() = ejecucion sincrona. Espera la respuesta antes de continuar.
     *  En un futuro escenario reactivo puro, devolveriamos Mono<List<Object>>.
     *
     * @SuppressWarnings("unchecked"):
     *  bodyToMono(List.class) entrega Mono<List> sin generics. El compilador
     *  lo marca como warning; lo silenciamos porque en runtime el JSON se
     *  deserializa correctamente a List<Map<String,Object>>.
     */
    @SuppressWarnings("unchecked")
    public List<Object> listar() {
        try {
            log.info("WebClient -> ms-telemetria GET /api/v1/telemetria");
            return telemetriaWebClient.get().uri("/api/v1/telemetria")
                    .retrieve().bodyToMono(List.class).block();
        } catch (Exception ex) {
            // Cualquier fallo (timeout, 5xx, conexion rechazada) -> lista vacia.
            // El log nivel ERROR aqui es importante: indica que el MS de
            // telemetria no respondio. El reporte se genera igual con datos
            // parciales (graceful degradation).
            log.error("Error consumiendo ms-telemetria: {}", ex.getMessage());
            return List.of();
        }
    }
}
