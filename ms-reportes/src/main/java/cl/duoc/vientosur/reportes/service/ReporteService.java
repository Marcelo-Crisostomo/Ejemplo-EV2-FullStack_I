package cl.duoc.vientosur.reportes.service;

import cl.duoc.vientosur.reportes.client.ContratosClient;
import cl.duoc.vientosur.reportes.client.InyeccionClient;
import cl.duoc.vientosur.reportes.client.TelemetriaClient;
import cl.duoc.vientosur.reportes.dto.ReporteRequestDto;
import cl.duoc.vientosur.reportes.exception.ResourceNotFoundException;
import cl.duoc.vientosur.reportes.model.Reporte;
import cl.duoc.vientosur.reportes.repository.ReporteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - ReporteService
 *
 * ============================================================
 * EL CORAZON DEL MS DE CONSOLIDACION (PATRON ORQUESTADOR / AGGREGATOR)
 * ============================================================
 *
 * QUE HACE:
 *  Construye un reporte regulatorio combinando datos provenientes de TRES
 *  microservicios distintos. Es el ejemplo mas claro del valor que aporta
 *  una arquitectura distribuida: ningun MS individual tiene esta vista;
 *  solo este servicio orquestador la produce.
 *
 * PATRON ORQUESTADOR (tambien llamado "Aggregator pattern"):
 *  Un servicio actua como director: invoca a varios MS, recibe sus
 *  respuestas, las combina/transforma y entrega un resultado unificado al
 *  cliente. Aqui:
 *      ReporteService -> TelemetriaClient -> ms-telemetria
 *                     -> InyeccionClient  -> ms-inyeccion
 *                     -> ContratosClient  -> ms-contratos
 *
 * LLAMADAS SECUENCIALES vs CONCURRENTES:
 *  Las 3 llamadas WebClient se hacen una despues de otra (.block() bloquea
 *  hasta que termina cada una). Esto se hizo asi por SIMPLICIDAD academica.
 *  En produccion convendria emitirlas en paralelo con Mono.zip(...) para
 *  reducir la latencia total: si cada llamada toma ~300ms, secuenciales
 *  son ~900ms y concurrentes son ~300ms (el tiempo de la mas lenta).
 *
 * GRACEFUL DEGRADATION (FALLO ELEGANTE):
 *  Cada cliente (TelemetriaClient/InyeccionClient/ContratosClient) atrapa
 *  sus excepciones y devuelve List.of() vacia si el MS remoto esta caido.
 *  Resultado: si ms-contratos no responde, el reporte se genera igual,
 *  solo que con totalContratosVigentes=0. Esto es CRUCIAL para un MS
 *  consolidador: NO debe romperse porque uno de sus origenes de datos
 *  falla. El error se loguea como ERROR para alerta operativa, pero el
 *  cliente final recibe un reporte parcial usable.
 *
 * REGLA DE ORO:
 *  El Service no sabe NADA de HTTP. No retorna ResponseEntity, no recibe
 *  HttpServletRequest. Simplemente coordina clientes, repositorio y reglas
 *  de negocio. Si manana cambiaramos de REST a mensajeria, este Service
 *  no se toca.
 *
 * INYECCION POR CONSTRUCTOR:
 *  Spring detecta el constructor con 4 parametros (repository + 3 clients)
 *  y los inyecta automaticamente. Cada cliente es un bean @Component
 *  registrado por su clase.
 */
@Service
public class ReporteService {

    private static final Logger log = LoggerFactory.getLogger(ReporteService.class);

    // Persistencia local del reporte una vez consolidado.
    private final ReporteRepository repository;
    // Tres clientes HTTP, uno por cada MS del que vamos a consumir datos.
    // Tenerlos separados respeta el principio de RESPONSABILIDAD UNICA.
    private final TelemetriaClient telemetriaClient;
    private final InyeccionClient inyeccionClient;
    private final ContratosClient contratosClient;

    // Inyeccion por constructor (recomendada por Spring desde 4.3+).
    // Permite declarar todos los colaboradores como final = inmutables y
    // facilita los tests pasando mocks sin necesidad del contenedor Spring.
    public ReporteService(ReporteRepository repository,
                          TelemetriaClient telemetriaClient,
                          InyeccionClient inyeccionClient,
                          ContratosClient contratosClient) {
        this.repository = repository;
        this.telemetriaClient = telemetriaClient;
        this.inyeccionClient = inyeccionClient;
        this.contratosClient = contratosClient;
    }

    /** Lista todos los reportes ya generados. Operacion local sin llamadas externas. */
    public List<Reporte> listar() { return repository.findAll(); }

    /**
     * Obtiene un reporte por id. Si no existe, lanza ResourceNotFoundException
     * que el GlobalExceptionHandler convierte en HTTP 404.
     */
    public Reporte obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reporte no encontrado id=" + id));
    }

    /**
     * METODO ESTRELLA: GENERA UN REPORTE CONSOLIDADO.
     *
     * Pasos:
     *  1) Llama a ms-telemetria para obtener todas las lecturas.
     *  2) Llama a ms-inyeccion para obtener inyecciones de la planta/periodo.
     *  3) Llama a ms-contratos para obtener contratos vigentes.
     *  4) Agrega todo en un Map<String,Object> (el "contenido" del reporte).
     *  5) Calcula KPIs derivados (ej. suma de MWh inyectados).
     *  6) Persiste el reporte y lo devuelve.
     *
     * Si alguno de los 3 MS esta caido, su cliente devuelve lista vacia y
     * el reporte se genera con datos parciales (graceful degradation).
     */
    public Reporte generar(ReporteRequestDto dto) {
        log.info("Generando reporte tipo={} planta={} periodo={}",
                dto.getTipo(), dto.getPlantaId(), dto.getPeriodo());

        // 1) ms-telemetria: total de lecturas registradas en el sistema.
        //    Si ms-telemetria esta caido, lecturas = [] y el reporte sigue.
        List<Object> lecturas = telemetriaClient.listar();
        // 2) ms-inyeccion: inyecciones SOLO de la planta y periodo solicitados.
        //    Aqui el filtrado lo hace el otro MS via path variables.
        List<Object> inyecciones = inyeccionClient.porPlantaPeriodo(dto.getPlantaId(), dto.getPeriodo());
        // 3) ms-contratos: contratos vigentes. Sirve para correlacionar la
        //    energia inyectada con clientes que la recibieron.
        List<Object> contratos = contratosClient.listar();

        // ---- AGREGACION ----
        // Mapa libre que sera el "body" del reporte. Se eligio Map (en vez
        // de un POJO especifico) por flexibilidad: distintos tipos de reporte
        // pueden incluir distintos campos sin cambiar el modelo.
        Map<String, Object> contenido = new HashMap<>();
        // Cantidades agregadas (KPIs principales del reporte).
        contenido.put("totalLecturasTelemetria", lecturas.size());
        contenido.put("inyeccionesEnPlantaPeriodo", inyecciones.size());
        contenido.put("totalContratosVigentes", contratos.size());
        // Detalle completo por si el receptor del reporte quiere auditar.
        contenido.put("inyeccionesDetalle", inyecciones);
        contenido.put("contratosDetalle", contratos);

        // ---- CALCULO DE KPI DERIVADO ----
        // Suma simple de los MWh inyectados al CEN durante el periodo.
        // Filtramos elementos que sean Map (proteccion ante respuestas
        // inesperadas del MS remoto) y leemos el campo "mwhInyectados".
        // Si el campo no es numerico, sumamos 0 para no romper el flujo.
        double mwhTotales = inyecciones.stream()
                .filter(o -> o instanceof Map)
                .mapToDouble(o -> {
                    Object v = ((Map<?,?>) o).get("mwhInyectados");
                    return v instanceof Number ? ((Number) v).doubleValue() : 0.0;
                }).sum();
        contenido.put("mwhInyectadosPeriodo", mwhTotales);

        // ---- PERSISTENCIA ----
        // Construimos el modelo Reporte con timestamp del momento de
        // generacion (importante para auditoria: muestra "cuando" se vio
        // ese estado del sistema, ya que los MS de origen pueden cambiar).
        Reporte r = new Reporte(null, dto.getTipo(), dto.getPeriodo(), dto.getPlantaId(),
                LocalDateTime.now(), contenido);
        Reporte guardado = repository.save(r);
        // Log con el resumen del reporte generado: util para depurar y
        // para evidenciar en la defensa que efectivamente se llamo a los 3 MS.
        log.info("Reporte id={} generado tipo={} con {} lecturas, {} inyecciones, {} contratos",
                guardado.getId(), dto.getTipo(), lecturas.size(), inyecciones.size(), contratos.size());
        return guardado;
    }

    /**
     * Elimina un reporte ya generado. Si no existe, lanza 404. No elimina
     * nada en los MS origen: solo borra el reporte consolidado local.
     */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Reporte no encontrado id=" + id);
        repository.deleteById(id);
    }
}
