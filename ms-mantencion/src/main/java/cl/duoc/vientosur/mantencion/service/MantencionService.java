package cl.duoc.vientosur.mantencion.service;

import cl.duoc.vientosur.mantencion.client.GeneradoresClient;
import cl.duoc.vientosur.mantencion.client.InventarioClient;
import cl.duoc.vientosur.mantencion.client.TecnicosClient;
import cl.duoc.vientosur.mantencion.dto.OrdenMantencionDto;
import cl.duoc.vientosur.mantencion.exception.BusinessException;
import cl.duoc.vientosur.mantencion.exception.ResourceNotFoundException;
import cl.duoc.vientosur.mantencion.model.OrdenMantencion;
import cl.duoc.vientosur.mantencion.repository.OrdenMantencionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - MantencionService (CORAZON DEL MICROSERVICIO)
 *
 * Esta clase es la mas importante del MS-MANTENCION y el ejemplo
 * estrella del proyecto: ORQUESTA TRES REGLAS DE NEGOCIO consumiendo
 * tres microservicios distintos via WebClient.
 *
 * REGLAS DE NEGOCIO IMPLEMENTADAS:
 *
 *  R2 - MANTENCION BLOQUEA GENERACION:
 *    Mientras una orden esta activa o en ejecucion, el generador NO
 *    debe estar produciendo energia. Por eso al activar la orden, este
 *    Service llama via WebClient -> ms-generadores y marca el generador
 *    como FUERA_DE_SERVICIO. Al cerrar la orden, lo vuelve a OPERATIVO.
 *
 *  R3 - REPUESTO OBLIGATORIO PARA CORRECTIVAS:
 *    Si tipoMantencion=CORRECTIVA, no podemos reparar sin el repuesto
 *    fisico. Por eso se llama via WebClient -> ms-inventario para
 *    reservar stock. Si stock=0, la orden queda en estado
 *    BLOQUEADA_POR_STOCK (estado terminal a la espera de reposicion).
 *
 *  R5 - TECNICO CERTIFICADO POR TIPO DE PLANTA:
 *    Solo tecnicos certificados y vigentes para el tipoPlanta pueden
 *    asignarse a la orden. Se valida via WebClient -> ms-tecnicos
 *    (GET /tecnicos/{id}/elegibilidad/{tipoPlanta}). Si no es elegible,
 *    se aborta con HTTP 422 (BusinessException).
 *
 * REGLA DE ORO DE LA CAPA SERVICE:
 *  - El Service NO sabe de HTTP (no recibe Request, no devuelve
 *    ResponseEntity). Recibe DTOs/objetos del dominio y devuelve
 *    objetos del dominio. Las excepciones que lanza son del dominio
 *    (ResourceNotFoundException, BusinessException).
 *  - Asi, si en el futuro cambiamos el controlador de REST a GraphQL
 *    o a un consumer de RabbitMQ, este Service no se toca.
 *
 * INYECCION POR CONSTRUCTOR DE 4 DEPENDENCIAS:
 *  - repository      : persistencia de las ordenes (in-memory).
 *  - tecnicosClient  : WebClient -> ms-tecnicos    (R5).
 *  - inventarioClient: WebClient -> ms-inventario  (R3).
 *  - generadoresClient:WebClient -> ms-generadores (R2).
 *  Cada cliente encapsula la comunicacion HTTP; este Service solo
 *  invoca metodos como verificarElegibilidad(), reservarStock() y
 *  cambiarEstado() sin saber detalles de URL/JSON/timeouts.
 */
@Service
public class MantencionService {

    private static final Logger log = LoggerFactory.getLogger(MantencionService.class);

    private final OrdenMantencionRepository repository;
    private final TecnicosClient tecnicosClient;
    private final InventarioClient inventarioClient;
    private final GeneradoresClient generadoresClient;

    /**
     * Inyeccion por constructor (recomendado por Spring desde 4.3+).
     * Permite declarar las dependencias como final (inmutables) y
     * facilita testear con mocks sin necesidad de Spring.
     */
    public MantencionService(OrdenMantencionRepository repository,
                             TecnicosClient tecnicosClient,
                             InventarioClient inventarioClient,
                             GeneradoresClient generadoresClient) {
        this.repository = repository;
        this.tecnicosClient = tecnicosClient;
        this.inventarioClient = inventarioClient;
        this.generadoresClient = generadoresClient;
    }

    /** Lista todas las ordenes. Operacion simple sin reglas. */
    public List<OrdenMantencion> listar() { return repository.findAll(); }

    /**
     * Busca una orden por id. Si no existe, lanza ResourceNotFoundException
     * que el GlobalExceptionHandler traducira a HTTP 404.
     */
    public OrdenMantencion obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada id=" + id));
    }

    /** Filtro por generador - util para "ver historial de mantenciones del generador X". */
    public List<OrdenMantencion> porGenerador(Long g) { return repository.findByGeneradorId(g); }

    /** Filtro por estado - util para reportes operativos (cuantas ordenes EN_EJECUCION, etc.). */
    public List<OrdenMantencion> porEstado(String e) { return repository.findByEstado(e); }

    /**
     * CREA UNA ORDEN DE MANTENCION (METODO MAS COMPLEJO DEL MS).
     *
     * ORDEN DE VALIDACIONES (R5 -> R3 -> R2). EL ORDEN IMPORTA:
     *   1. R5 PRIMERO porque es la validacion mas BARATA y mas LOGICA:
     *      preguntar "es el tecnico apto?" no consume recursos del
     *      sistema (no reserva stock, no bloquea generadores). Si el
     *      tecnico no esta certificado, fallamos rapido y dejamos todo
     *      el sistema intacto.
     *
     *   2. R3 SEGUNDO porque PUEDE generar efectos colaterales: al
     *      reservar stock en ms-inventario, si la cantidad es 0 se
     *      genera automaticamente una SolicitudCompra. Hacerlo despues
     *      de R5 garantiza que solo gastamos esa accion cuando el
     *      tecnico ya esta validado.
     *
     *   3. R2 ULTIMO porque es el efecto mas DESTRUCTIVO: marcar el
     *      generador como FUERA_DE_SERVICIO detiene la produccion de
     *      energia. Solo lo hacemos cuando estamos seguros que la
     *      orden quedara realmente ACTIVA (no BLOQUEADA_POR_STOCK).
     *
     * PRINCIPIO: validar antes de modificar. Si invertieramos el
     * orden (R2 primero), podriamos dejar un generador apagado para
     * una orden que despues se rechaza por R5/R3, perdiendo produccion.
     */
    public OrdenMantencion crear(OrdenMantencionDto dto) {
        log.info("Creando orden mantencion gen={} tipo={} tecnico={}",
                dto.getGeneradorId(), dto.getTipoMantencion(), dto.getTecnicoId());

        // ============================================================
        // R5 - ELEGIBILIDAD DEL TECNICO (validacion mas barata, va 1ro)
        // ============================================================
        // Llamamos a ms-tecnicos via WebClient para preguntar:
        //   "El tecnico {id} esta certificado y vigente para tipoPlanta?"
        // El client devuelve un Map o null si ms-tecnicos no responde.
        Map<String, Object> elegibilidad = tecnicosClient.verificarElegibilidad(dto.getTecnicoId(), dto.getTipoPlanta());
        if (elegibilidad == null) {
            // null = ms-tecnicos cayo o hubo error de red. No podemos
            // crear ordenes "a ciegas" sin validar al tecnico.
            // 422 al cliente final - "fallar elegante".
            throw new BusinessException("ms-tecnicos no disponible. No se puede validar la asignacion del tecnico.");
        }
        if (!Boolean.TRUE.equals(elegibilidad.get("elegible"))) {
            // ms-tecnicos respondio explicitamente "no es elegible".
            // Caso tipico: certificacion vencida, sin certificacion para
            // ese tipoPlanta, o tecnico inactivo.
            String motivo = String.valueOf(elegibilidad.getOrDefault("motivo", "tecnico no elegible"));
            log.warn("R5 violada: tecnico {} no elegible para {} - {}", dto.getTecnicoId(), dto.getTipoPlanta(), motivo);
            throw new BusinessException("R5: el tecnico " + dto.getTecnicoId() +
                    " no esta certificado/vigente para tipo " + dto.getTipoPlanta() + " (" + motivo + ")");
        }
        // Si llegamos aqui, R5 paso: el tecnico esta validado.

        // Estado inicial por defecto: ACTIVA (R3 puede degradarlo).
        String estado = "ACTIVA";

        // ============================================================
        // R3 - REPUESTO OBLIGATORIO PARA CORRECTIVA (segunda validacion)
        // ============================================================
        // Solo aplica si tipoMantencion=CORRECTIVA. Las PREVENTIVAs no
        // requieren repuesto (son de rutina).
        if ("CORRECTIVA".equalsIgnoreCase(dto.getTipoMantencion())) {
            // Validacion local primero: el codigo del repuesto es
            // obligatorio si es correctiva (en el DTO es opcional porque
            // las PREVENTIVAs no lo necesitan).
            if (dto.getCodigoComponenteRequerido() == null || dto.getCodigoComponenteRequerido().isBlank()) {
                throw new BusinessException("R3: mantencion CORRECTIVA requiere codigoComponenteRequerido");
            }
            // Si la cantidad no viene, asumimos 1 unidad por defecto.
            int cantidad = dto.getCantidadComponente() != null ? dto.getCantidadComponente() : 1;
            // Llamada via WebClient -> ms-inventario para reservar stock.
            // El client devuelve un Map con {disponible: bool, stockActual: int}
            // o null si ms-inventario no responde.
            Map<String, Object> reserva = inventarioClient.reservarStock(dto.getCodigoComponenteRequerido(), cantidad);
            if (reserva == null) {
                // ms-inventario cayo - no podemos seguir sin saber stock.
                throw new BusinessException("ms-inventario no disponible. No se puede validar el stock del repuesto.");
            }
            if (!Boolean.TRUE.equals(reserva.get("disponible"))) {
                // Stock insuficiente: la orden NO se aborta (a diferencia
                // de R5), sino que cambia su estado a BLOQUEADA_POR_STOCK.
                // Es un ESTADO TERMINAL a la espera de reposicion de
                // stock: la orden queda registrada para que cuando llegue
                // el repuesto pueda activarse manualmente. Tipicamente
                // ms-inventario habra disparado una SolicitudCompra.
                estado = "BLOQUEADA_POR_STOCK";
                log.warn("R3: orden creada en estado BLOQUEADA_POR_STOCK - componente={} stock={}",
                        dto.getCodigoComponenteRequerido(), reserva.get("stockActual"));
            }
        }

        // PERSISTENCIA: mapeo manual DTO -> Model.
        // Los campos fechaInicio y fechaCierre van en null (los marcara
        // el sistema al iniciar/cerrar). El estado lo decidieron R3/R5.
        OrdenMantencion o = new OrdenMantencion(null, dto.getGeneradorId(), dto.getPlantaId(),
                dto.getTipoPlanta(), dto.getTipoMantencion(), dto.getDescripcion(),
                dto.getTecnicoId(), dto.getCodigoComponenteRequerido(), dto.getCantidadComponente(),
                dto.getFechaProgramada(), null, null, estado);
        OrdenMantencion guardada = repository.save(o);

        // ============================================================
        // R2 - MANTENCION BLOQUEA GENERACION (efecto colateral final)
        // ============================================================
        // Solo bloqueamos el generador si la orden quedo realmente
        // ACTIVA. Si quedo BLOQUEADA_POR_STOCK no tiene sentido apagar
        // el generador: la orden no se puede ejecutar todavia, asi que
        // el generador sigue produciendo hasta que llegue el stock.
        if ("ACTIVA".equals(estado)) {
            generadoresClient.cambiarEstado(dto.getGeneradorId(), "FUERA_DE_SERVICIO");
            log.info("R2: generador {} marcado FUERA_DE_SERVICIO por orden id={}", dto.getGeneradorId(), guardada.getId());
        }
        return guardada;
    }

    /**
     * INICIA UNA ORDEN (transicion ACTIVA -> EN_EJECUCION).
     *
     * Se invoca cuando el tecnico llega al sitio y comienza el trabajo.
     *  - Valida que la orden este ACTIVA (no BLOQUEADA, no EN_EJECUCION,
     *    no CERRADA). Una orden BLOQUEADA_POR_STOCK no puede iniciarse.
     *  - Marca fechaInicio = ahora.
     *  - DISPARA R2 nuevamente: confirma que el generador este
     *    FUERA_DE_SERVICIO (idempotente: si ya estaba bloqueado, no
     *    pasa nada; si por alguna razon volvio a OPERATIVO, lo bloquea
     *    de nuevo).
     */
    public OrdenMantencion iniciar(Long id) {
        OrdenMantencion o = obtener(id);
        if (!"ACTIVA".equals(o.getEstado())) {
            // Solo ordenes ACTIVA pueden iniciarse. EN_EJECUCION ya esta
            // iniciada, CERRADA termino, BLOQUEADA_POR_STOCK no tiene
            // repuesto. 422 Unprocessable Entity.
            throw new BusinessException("Solo ordenes ACTIVAS se pueden iniciar. Estado actual=" + o.getEstado());
        }
        o.setEstado("EN_EJECUCION");
        o.setFechaInicio(LocalDateTime.now());
        // R2: confirmar bloqueo del generador via WebClient -> ms-generadores.
        // Es idempotente: si ya estaba FUERA_DE_SERVICIO, no cambia nada.
        generadoresClient.cambiarEstado(o.getGeneradorId(), "FUERA_DE_SERVICIO");
        log.info("Orden id={} iniciada (EN_EJECUCION)", id);
        return repository.save(o);
    }

    /**
     * CIERRA UNA ORDEN (transicion -> CERRADA).
     *
     * Se invoca cuando el tecnico finaliza el trabajo.
     *  - Valida que la orden no este ya CERRADA (idempotencia: cerrar
     *    dos veces es un error del cliente).
     *  - Marca fechaCierre = ahora.
     *  - DISPARA R2 inverso: el generador vuelve a OPERATIVO via
     *    WebClient -> ms-generadores. Esta es la accion clave que
     *    "libera" al generador para producir energia nuevamente.
     */
    public OrdenMantencion cerrar(Long id) {
        OrdenMantencion o = obtener(id);
        if ("CERRADA".equals(o.getEstado())) {
            // Idempotencia explicita: cerrar una orden ya cerrada es
            // un error de logica del cliente. 422 Unprocessable Entity.
            throw new BusinessException("Orden id=" + id + " ya esta CERRADA");
        }
        o.setEstado("CERRADA");
        o.setFechaCierre(LocalDateTime.now());
        // R2 inverso: re-habilitamos el generador. Esta es la accion
        // que cierra el ciclo de la regla R2 (mantencion bloquea
        // generacion durante su ejecucion, y la libera al finalizar).
        generadoresClient.cambiarEstado(o.getGeneradorId(), "OPERATIVO");
        log.info("Orden id={} CERRADA. Generador {} OPERATIVO nuevamente", id, o.getGeneradorId());
        return repository.save(o);
    }

    /**
     * Actualiza campos modificables de una orden existente.
     * Solo se permiten cambios en datos descriptivos (descripcion,
     * fechaProgramada, repuesto). NO se permite cambiar estado por
     * aqui: para eso existen iniciar() y cerrar() que aplican R2.
     */
    public OrdenMantencion actualizar(Long id, OrdenMantencionDto dto) {
        OrdenMantencion o = obtener(id);
        o.setDescripcion(dto.getDescripcion());
        o.setFechaProgramada(dto.getFechaProgramada());
        o.setTipoMantencion(dto.getTipoMantencion());
        o.setCodigoComponenteRequerido(dto.getCodigoComponenteRequerido());
        o.setCantidadComponente(dto.getCantidadComponente());
        return repository.save(o);
    }

    /**
     * Elimina una orden. Antes valida que existe (404 si no).
     * En produccion conviene NO eliminar fisicamente sino marcar como
     * "anulada" para mantener trazabilidad historica.
     */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Orden no encontrada id=" + id);
        repository.deleteById(id);
    }
}
