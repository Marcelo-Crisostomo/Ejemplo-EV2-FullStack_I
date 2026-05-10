package cl.duoc.vientosur.inyeccion.service;

import cl.duoc.vientosur.inyeccion.client.TelemetriaClient;
import cl.duoc.vientosur.inyeccion.dto.InyeccionDto;
import cl.duoc.vientosur.inyeccion.exception.BusinessException;
import cl.duoc.vientosur.inyeccion.exception.ResourceNotFoundException;
import cl.duoc.vientosur.inyeccion.model.Inyeccion;
import cl.duoc.vientosur.inyeccion.repository.InyeccionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SERVICE - InyeccionService
 *
 * Pertenece a la capa SERVICE del patron CSR. Concentra la LOGICA DE NEGOCIO
 * de las inyecciones al CEN y, ademas, es el ejemplo mas claro de
 * COMUNICACION ENTRE MICROSERVICIOS via WebClient.
 *
 * REGLA DE ORO:
 *  - El Service NO sabe de HTTP entrante (no maneja Request ni ResponseEntity).
 *  - SI conoce HTTP saliente: usa TelemetriaClient (que internamente usa
 *    WebClient) para hablar con ms-telemetria. Esto es estandar en MS.
 *
 * REGLA R1 (de telemetria, replicada aqui):
 *  - Antes de aceptar una nueva inyeccion, se debe verificar que el generador
 *    tenga lecturas en ms-telemetria. Si no las tiene, no se puede reportar
 *    al CEN porque no habria evidencia objetiva de la produccion.
 *  - Se invoca telemetriaClient.obtenerLecturasGenerador(generadorId). Si la
 *    lista viene vacia o null, se lanza BusinessException -> HTTP 422.
 *
 * FLUJO PRINCIPAL DE NEGOCIO:
 *  1) POST /api/v1/inyecciones -> registrar(dto):
 *     - valida telemetria contra ms-telemetria.
 *     - persiste con estado PENDIENTE.
 *  2) PATCH /api/v1/inyecciones/{id}/reportar-cen -> reportarCEN(id):
 *     - cambia el estado a REPORTADO_CEN (transicion irreversible).
 *     - rechaza el cambio si ya estaba REPORTADO_CEN (idempotencia explicita
 *       hacia el cliente).
 *
 * INYECCION POR CONSTRUCTOR:
 *  - Spring inyecta InyeccionRepository y TelemetriaClient.
 *  - Final + constructor permite tests unitarios pasando mocks sin Spring.
 *
 * LOGS SLF4J:
 *  - log.info(... , {} , parametro) es eficiente porque solo formatea si
 *    el nivel esta activo. Evita System.out.println.
 */
@Service
public class InyeccionService {

    private static final Logger log = LoggerFactory.getLogger(InyeccionService.class);

    private final InyeccionRepository repository;
    // Cliente HTTP hacia ms-telemetria. Encapsula la llamada WebClient.
    private final TelemetriaClient telemetriaClient;

    public InyeccionService(InyeccionRepository repository, TelemetriaClient telemetriaClient) {
        this.repository = repository;
        this.telemetriaClient = telemetriaClient;
    }

    /** Lista todas las inyecciones. */
    public List<Inyeccion> listar() { return repository.findAll(); }

    /** Obtiene una inyeccion por id. Si no existe -> 404 via ResourceNotFoundException. */
    public Inyeccion obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inyeccion no encontrada id=" + id));
    }

    /** Filtro por periodo (YYYY-MM). Util para reportes mensuales. */
    public List<Inyeccion> porPeriodo(String periodo) { return repository.findByPeriodo(periodo); }

    /** Filtro por planta + periodo. Util para reportes por planta. */
    public List<Inyeccion> porPlantaPeriodo(Long plantaId, String periodo) {
        return repository.findByPlantaIdAndPeriodo(plantaId, periodo);
    }

    /**
     * REGISTRA UNA NUEVA INYECCION.
     *
     * Pasos:
     *  1) Loguea la solicitud (trazabilidad).
     *  2) VERIFICACION INTER-MS: consulta ms-telemetria via WebClient
     *     (telemetriaClient.obtenerLecturasGenerador) para verificar que el
     *     generador tiene lecturas registradas. Si la lista es null o vacia,
     *     se rechaza la operacion con BusinessException -> 422.
     *     -> Esto implementa R1: no se puede reportar al CEN sin telemetria.
     *  3) Si pasa la validacion, se construye la entidad Inyeccion con
     *     estadoReporte="PENDIENTE" y se persiste.
     *
     * NOTA SOBRE TOLERANCIA A FALLOS:
     *  - El TelemetriaClient atrapa errores de red y devuelve List.of() para
     *    evitar que un fallo de ms-telemetria tumbe a este MS. En este flujo,
     *    una lista vacia se interpreta como "no hay telemetria" y se rechaza
     *    la inyeccion (fallo conservador, mejor no reportar al CEN sin datos).
     */
    public Inyeccion registrar(InyeccionDto dto) {
        log.info("Registrando inyeccion gen={} planta={} fecha={} mwh={}",
                dto.getGeneradorId(), dto.getPlantaId(), dto.getFecha(), dto.getMwhInyectados());

        // Verificacion R1 via WebClient: ms-inyeccion -> ms-telemetria.
        List<Object> lecturas = telemetriaClient.obtenerLecturasGenerador(dto.getGeneradorId());
        if (lecturas == null || lecturas.isEmpty()) {
            // Sin telemetria no se puede reportar al CEN -> 422.
            throw new BusinessException("R1: el generador " + dto.getGeneradorId()
                    + " no tiene telemetria registrada. No se puede reportar inyeccion al CEN.");
        }

        // Validacion superada -> creamos la inyeccion en estado PENDIENTE.
        // El reporte oficial al CEN se hace en un paso posterior (reportarCEN).
        Inyeccion i = new Inyeccion(null, dto.getGeneradorId(), dto.getPlantaId(),
                dto.getFecha(), dto.getPeriodo(), dto.getMwhInyectados(), "PENDIENTE");
        return repository.save(i);
    }

    /**
     * REPORTA LA INYECCION AL CEN (cambia estado PENDIENTE -> REPORTADO_CEN).
     *
     * Endpoint asociado: PATCH /api/v1/inyecciones/{id}/reportar-cen.
     *
     * Reglas:
     *  - Si la inyeccion no existe -> 404.
     *  - Si ya estaba REPORTADO_CEN -> 422 (no se permite reportar dos veces;
     *    si lo permitieramos podria generarse un doble registro en el CEN).
     *  - En caso valido: se actualiza el estado y se persiste.
     *
     * En produccion este metodo tambien dispararia una llamada al sistema del
     * CEN. Aqui simulamos esa parte cambiando solo el estado local.
     */
    public Inyeccion reportarCEN(Long id) {
        Inyeccion i = obtener(id);
        if ("REPORTADO_CEN".equals(i.getEstadoReporte())) {
            throw new BusinessException("La inyeccion " + id + " ya fue reportada al CEN");
        }
        i.setEstadoReporte("REPORTADO_CEN");
        log.info("Inyeccion id={} REPORTADA al CEN", id);
        return repository.save(i);
    }

    /**
     * Actualiza algunos campos de la inyeccion (mwh, fecha, periodo).
     * No toca el estadoReporte: ese flujo es exclusivo de reportarCEN.
     */
    public Inyeccion actualizar(Long id, InyeccionDto dto) {
        Inyeccion i = obtener(id);
        i.setMwhInyectados(dto.getMwhInyectados());
        i.setFecha(dto.getFecha());
        i.setPeriodo(dto.getPeriodo());
        return repository.save(i);
    }

    /** Elimina una inyeccion. Verifica antes que exista -> 404 explicito si no. */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Inyeccion no encontrada id=" + id);
        repository.deleteById(id);
    }
}
