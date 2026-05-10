package cl.duoc.vientosur.tecnicos.service;

import cl.duoc.vientosur.tecnicos.dto.TecnicoDto;
import cl.duoc.vientosur.tecnicos.exception.BusinessException;
import cl.duoc.vientosur.tecnicos.exception.ResourceNotFoundException;
import cl.duoc.vientosur.tecnicos.model.Tecnico;
import cl.duoc.vientosur.tecnicos.repository.TecnicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - TecnicoService
 *
 * Capa SERVICE del patron CSR. Concentra la LOGICA DE NEGOCIO del MS
 * tecnicos: CRUD basico + las dos operaciones criticas que materializan
 * la regla R5 del proyecto.
 *
 * --------------------------------------------------------------------
 * REGLA R5 (NUCLEO DEL MS):
 *   "Un tecnico solo puede ser asignado a una mantencion si:
 *    (a) posee CERTIFICACION para el tipo de planta donde se realizara,
 *    (b) esa certificacion esta VIGENTE (fecha expiracion >= hoy),
 *    (c) el tecnico esta DISPONIBLE (estado DISPONIBLE o EN_TURNO)."
 *
 * Esta regla se aplica en dos endpoints publicos que ms-mantencion
 * consume via WebClient ANTES de aceptar la creacion de una mantencion:
 *   - GET /api/v1/tecnicos/{id}/certificacion-vigente
 *   - GET /api/v1/tecnicos/{id}/elegibilidad/{tipoPlanta}
 *
 * Si el chequeo falla, ms-mantencion debe rechazar la asignacion. Asi se
 * mantiene la integridad cross-service sin compartir base de datos.
 * --------------------------------------------------------------------
 *
 * REGLA DE ORO:
 *  - El Service NO sabe nada de HTTP. Recibe DTOs/IDs y devuelve objetos
 *    del dominio o estructuras simples (Map). Si rompe una regla, lanza
 *    excepciones del dominio que el handler global traduce a HTTP.
 *
 * Servicio que ademas del CRUD basico provee la verificacion para la
 * REGLA R5: Tecnico solo puede ser asignado a una mantencion si posee
 * certificacion vigente para el tipo de planta.
 */
@Service
public class TecnicoService {

    private static final Logger log = LoggerFactory.getLogger(TecnicoService.class);

    private final TecnicoRepository repository;

    // Inyeccion por constructor (preferida sobre @Autowired en campos).
    public TecnicoService(TecnicoRepository repository) { this.repository = repository; }

    /** Devuelve todos los tecnicos. */
    public List<Tecnico> listar() { return repository.findAll(); }

    /** Busca por id; lanza 404 si no existe. */
    public Tecnico obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tecnico no encontrado id=" + id));
    }

    /**
     * Crea un nuevo tecnico.
     * REGLA DE NEGOCIO LOCAL: el RUT debe ser unico. Si ya existe, lanza
     * BusinessException -> HTTP 422.
     * Si no se especifica estado, asume DISPONIBLE (regla por defecto).
     */
    public Tecnico crear(TecnicoDto dto) {
        log.info("Creando tecnico rut={}", dto.getRut());
        if (repository.findByRut(dto.getRut()).isPresent()) {
            throw new BusinessException("Ya existe un tecnico con RUT " + dto.getRut());
        }
        Tecnico t = new Tecnico(null, dto.getRut(), dto.getNombre(), dto.getApellido(),
                dto.getEspecialidad(), dto.getCertificacionesTipoPlanta(),
                dto.getFechaExpiracionCertificacion(), dto.getPlantaAsignadaId(),
                dto.getEstado() != null ? dto.getEstado() : "DISPONIBLE");
        return repository.save(t);
    }

    /** Actualiza datos editables del tecnico. */
    public Tecnico actualizar(Long id, TecnicoDto dto) {
        Tecnico t = obtener(id);
        t.setRut(dto.getRut());
        t.setNombre(dto.getNombre());
        t.setApellido(dto.getApellido());
        t.setEspecialidad(dto.getEspecialidad());
        t.setCertificacionesTipoPlanta(dto.getCertificacionesTipoPlanta());
        t.setFechaExpiracionCertificacion(dto.getFechaExpiracionCertificacion());
        t.setPlantaAsignadaId(dto.getPlantaAsignadaId());
        // El estado solo se actualiza si viene en el DTO (PUT parcial-friendly).
        if (dto.getEstado() != null) t.setEstado(dto.getEstado());
        return repository.save(t);
    }

    /** Elimina un tecnico. Lanza 404 si no existe. */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Tecnico no encontrado id=" + id);
        repository.deleteById(id);
    }

    /**
     * R5 - VERIFICA SOLO LA VIGENCIA TEMPORAL DE LA CERTIFICACION.
     *
     * Comprobacion: fechaExpiracion >= hoy.
     *  - Si la fecha es null, NO esta vigente (defensivo: tecnico mal cargado).
     *  - Si la fecha es estrictamente anterior a hoy, esta VENCIDA.
     *  - Si es hoy o futura, esta VIGENTE.
     *
     * Devuelve un Map con los datos de respaldo para que el cliente
     * (otro MS o frontend) pueda mostrar al usuario por que esta o no
     * vigente, sin tener que volver a llamar para detalles.
     *
     * Este endpoint se expone publico porque ms-mantencion lo consume
     * sin autenticar (validacion cross-service).
     */
    public Map<String, Object> certificacionVigente(Long id) {
        Tecnico t = obtener(id);
        // Vigencia = fecha expiracion >= LocalDate.now().
        // !isBefore(now) cubre el caso "expira hoy mismo" como vigente.
        boolean vigente = t.getFechaExpiracionCertificacion() != null
                && !t.getFechaExpiracionCertificacion().isBefore(LocalDate.now());
        Map<String, Object> resp = new HashMap<>();
        resp.put("tecnicoId", id);
        resp.put("rut", t.getRut());
        resp.put("certificacionesTipoPlanta", t.getCertificacionesTipoPlanta());
        resp.put("fechaExpiracion", t.getFechaExpiracionCertificacion());
        resp.put("vigente", vigente);
        log.info("Certificacion del tecnico id={} vigente={}", id, vigente);
        return resp;
    }

    /**
     * R5 COMPLETA - ELEGIBILIDAD INTEGRAL DE UN TECNICO PARA UN TIPO DE PLANTA.
     *
     * Este es el metodo mas importante del MS. Valida los TRES requisitos
     * que pide R5 y devuelve un Map con resultado detallado:
     *
     *   1) tieneCert  : el tecnico esta certificado en el tipo de planta
     *                   solicitado (ej. "EOLICA"). Comparacion case-insensitive
     *                   por robustez ante distintos casing del cliente.
     *   2) vigente    : su certificacion no esta vencida (misma logica que
     *                   el metodo certificacionVigente).
     *   3) disponible : su estado es DISPONIBLE o EN_TURNO. Un tecnico en
     *                   VACACIONES o LICENCIA no puede aceptar mantenciones
     *                   nuevas aunque este certificado y vigente.
     *
     * elegible = tieneCert AND vigente AND disponible
     *
     * Si NO es elegible, calculamos el "motivo" en orden de precedencia
     * (sin certificacion -> vencida -> no disponible) para dar feedback
     * util al cliente:
     *  - "Sin certificacion para EOLICA"  (problema mas estructural)
     *  - "Certificacion vencida"          (problema administrativo)
     *  - "Tecnico no disponible"          (problema temporal)
     *
     * COMO LO USA ms-mantencion (flujo R5 cross-service):
     *   1. Operador crea mantencion via POST a ms-mantencion.
     *   2. ms-mantencion lee el tipo de planta desde ms-plantas (WebClient).
     *   3. ms-mantencion llama GET /tecnicos/{id}/elegibilidad/{tipoPlanta}.
     *   4. Si elegible == false, rechaza la mantencion con 422 + motivo.
     *
     * El log de WARN cuando no es elegible facilita auditar rechazos en
     * los logs del MS.
     */
    public Map<String, Object> esElegible(Long id, String tipoPlanta) {
        Tecnico t = obtener(id);

        // (a) Certificacion para el tipo de planta solicitado.
        // anyMatch case-insensitive: aceptamos "eolica" o "EOLICA".
        boolean tieneCert = t.getCertificacionesTipoPlanta() != null
                && t.getCertificacionesTipoPlanta().stream().anyMatch(tp -> tp.equalsIgnoreCase(tipoPlanta));

        // (b) Certificacion vigente (fecha de expiracion no anterior a hoy).
        boolean vigente = t.getFechaExpiracionCertificacion() != null
                && !t.getFechaExpiracionCertificacion().isBefore(LocalDate.now());

        // (c) Disponibilidad operacional.
        // EN_TURNO se considera disponible porque el sistema asigna mantenciones
        // dentro del turno; si fuera VACACIONES o LICENCIA, no puede.
        boolean disponible = "DISPONIBLE".equalsIgnoreCase(t.getEstado()) || "EN_TURNO".equalsIgnoreCase(t.getEstado());

        Map<String, Object> resp = new HashMap<>();
        resp.put("tecnicoId", id);
        resp.put("tipoPlanta", tipoPlanta);
        resp.put("tieneCertificacion", tieneCert);
        resp.put("certificacionVigente", vigente);
        resp.put("disponible", disponible);
        // R5 exige las TRES condiciones. Basta con que una falte para no ser elegible.
        boolean elegible = tieneCert && vigente && disponible;
        resp.put("elegible", elegible);
        if (!elegible) {
            // Motivo en orden de precedencia: el primer requisito que falla
            // es el que se reporta. Asi el cliente ve el problema mas
            // estructural primero.
            String motivo = !tieneCert ? "Sin certificacion para " + tipoPlanta
                    : !vigente ? "Certificacion vencida"
                    : "Tecnico no disponible";
            resp.put("motivo", motivo);
            log.warn("R5: tecnico id={} NO elegible para {} - {}", id, tipoPlanta, motivo);
        }
        return resp;
    }

    /** Lista los tecnicos asignados a una planta. */
    public List<Tecnico> porPlanta(Long plantaId) { return repository.findByPlantaAsignadaId(plantaId); }
}
