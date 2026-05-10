package cl.duoc.vientosur.reportes.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * CLIENT - ContratosClient
 *
 * Es el "PUENTE" entre ms-reportes y ms-contratos. Representa la API del
 * MS de contratos desde la perspectiva del consumidor.
 *
 * QUE OFRECE ms-contratos:
 *  Gestiona los contratos vigentes con clientes finales (PPA - Power
 *  Purchase Agreements, contratos a 10/15/20 anos). El reporte regulatorio
 *  usa esta info para correlacionar la energia generada con los acuerdos
 *  comerciales que respalda.
 *
 * METODO:
 *  - listar(): trae todos los contratos. El reporte usa el size como KPI
 *    "totalContratosVigentes" y el detalle completo se incluye en el campo
 *    "contratosDetalle" del reporte para auditoria.
 *
 * POR QUE ESTE CLIENTE ESTA SEPARADO:
 *  Single Responsibility: un cliente por cada MS al que hablamos.
 *  Tener TelemetriaClient + InyeccionClient + ContratosClient como tres
 *  clases independientes deja explicito en el codigo que ms-reportes
 *  depende de TRES microservicios distintos. Esto:
 *      - Facilita el diagrama de arquitectura (3 cajas, 3 flechas).
 *      - Permite tests unitarios mocks por separado.
 *      - Si un cliente cambia su API, modificamos solo SU clase.
 *
 * GRACEFUL DEGRADATION:
 *  Si ms-contratos esta caido, este cliente devuelve List.of() vacia. El
 *  reporte se genera igual con 0 contratos y se loguea ERROR. El cliente
 *  final sigue recibiendo un reporte usable (con telemetria + inyeccion).
 *
 * @Component:
 *  Le dice a Spring que registre esta clase como bean para poder inyectarla
 *  en el ReporteService. Semanticamente: "esto es infraestructura de
 *  comunicacion, no logica de negocio".
 */
@Component
public class ContratosClient {
    private static final Logger log = LoggerFactory.getLogger(ContratosClient.class);
    // WebClient con baseUrl=http://localhost:8088 (configurado en WebClientConfig).
    private final WebClient contratosWebClient;
    // Inyeccion por constructor: Spring resuelve el bean por nombre del parametro.
    public ContratosClient(WebClient contratosWebClient) { this.contratosWebClient = contratosWebClient; }

    /**
     * Llama a GET http://ms-contratos/api/v1/contratos y devuelve todos
     * los contratos vigentes en el sistema.
     *
     * SUMA AL REPORTE:
     *  El ReporteService usa size() como KPI "totalContratosVigentes" y
     *  guarda la lista completa en "contratosDetalle" para que el reporte
     *  sea auditable (la autoridad puede ver QUE contratos existen).
     *
     * .block() convierte la operacion reactiva (Mono<List>) en sincrona,
     * adecuado para nuestro flujo secuencial de consolidacion.
     */
    @SuppressWarnings("unchecked")
    public List<Object> listar() {
        try {
            log.info("WebClient -> ms-contratos GET /api/v1/contratos");
            return contratosWebClient.get().uri("/api/v1/contratos")
                    .retrieve().bodyToMono(List.class).block();
        } catch (Exception ex) {
            // Caida del MS de contratos -> reporte con datos parciales (0 contratos).
            // El error se loguea pero NO se propaga, para no romper el reporte.
            log.error("Error consumiendo ms-contratos: {}", ex.getMessage());
            return List.of();
        }
    }
}
