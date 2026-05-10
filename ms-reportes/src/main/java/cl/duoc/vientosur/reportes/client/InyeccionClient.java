package cl.duoc.vientosur.reportes.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * CLIENT - InyeccionClient
 *
 * Es el "PUENTE" entre ms-reportes y ms-inyeccion. Representa la API del
 * MS de inyeccion al CEN desde la perspectiva del consumidor.
 *
 * QUE OFRECE ms-inyeccion:
 *  Registra cuanta energia (MWh) inyecto cada planta al CEN (Coordinador
 *  Electrico Nacional) en cada periodo. Es la fuente principal de los KPIs
 *  regulatorios del reporte.
 *
 * METODOS:
 *  - porPeriodo(periodo): inyecciones en TODO el sistema para un periodo.
 *  - porPlantaPeriodo(plantaId, periodo): inyecciones de UNA planta en un
 *    periodo (filtrado mas fino, usado por el reporte CEN/SEC).
 *
 * EL ReporteService usa porPlantaPeriodo() porque cada reporte habla de UNA
 * planta especifica. La suma de mwhInyectados de la lista resultante es el
 * KPI principal del reporte regulatorio.
 *
 * POR QUE ESTE CLIENTE ESTA SEPARADO DE TelemetriaClient/ContratosClient:
 *  Single Responsibility: un cliente por MS. Asi cada uno tiene su propio
 *  WebClient configurado con la URL correcta, sus propios logs y su propia
 *  estrategia de manejo de errores.
 *
 * GRACEFUL DEGRADATION:
 *  Si ms-inyeccion esta caido, ambos metodos devuelven List.of() vacia. El
 *  reporte se genera igual con 0 inyecciones y 0 MWh (graceful degradation).
 *  El error se loguea como ERROR para alerta operativa.
 */
@Component
public class InyeccionClient {
    private static final Logger log = LoggerFactory.getLogger(InyeccionClient.class);
    // WebClient con baseUrl=http://localhost:8089 (configurado en WebClientConfig).
    private final WebClient inyeccionWebClient;
    // Inyeccion por constructor: Spring busca un bean WebClient cuyo nombre
    // coincida con el parametro (inyeccionWebClient).
    public InyeccionClient(WebClient inyeccionWebClient) { this.inyeccionWebClient = inyeccionWebClient; }

    /**
     * GET /api/v1/inyecciones/periodo/{periodo}
     *
     * Lista TODAS las inyecciones del periodo (de cualquier planta).
     * Util para reportes globales del sistema.
     */
    @SuppressWarnings("unchecked")
    public List<Object> porPeriodo(String periodo) {
        try {
            log.info("WebClient -> ms-inyeccion GET /api/v1/inyecciones/periodo/{}", periodo);
            // .uri con placeholder: Spring sustituye {p} por el valor de periodo
            // encodeandolo de forma segura para la URL.
            return inyeccionWebClient.get().uri("/api/v1/inyecciones/periodo/{p}", periodo)
                    .retrieve().bodyToMono(List.class).block();
        } catch (Exception ex) {
            log.error("Error consumiendo ms-inyeccion: {}", ex.getMessage());
            return List.of();
        }
    }

    /**
     * GET /api/v1/inyecciones/planta/{plantaId}/periodo/{periodo}
     *
     * Lista las inyecciones de UNA planta en UN periodo. Es el metodo que
     * usa el ReporteService para los reportes CEN/SEC/GERENCIAL, donde
     * cada reporte habla de una sola planta.
     *
     * El filtrado lo hace ms-inyeccion (no este cliente): le pasamos los
     * dos parametros y nos devuelve solo lo relevante. Asi minimizamos
     * el trafico de red y la memoria usada en este MS.
     */
    @SuppressWarnings("unchecked")
    public List<Object> porPlantaPeriodo(Long plantaId, String periodo) {
        try {
            log.info("WebClient -> ms-inyeccion GET planta={} periodo={}", plantaId, periodo);
            return inyeccionWebClient.get()
                    .uri("/api/v1/inyecciones/planta/{p}/periodo/{per}", plantaId, periodo)
                    .retrieve().bodyToMono(List.class).block();
        } catch (Exception ex) {
            // Caida del MS de inyeccion -> reporte con datos parciales (0 inyecciones).
            log.error("Error consumiendo ms-inyeccion: {}", ex.getMessage());
            return List.of();
        }
    }
}
