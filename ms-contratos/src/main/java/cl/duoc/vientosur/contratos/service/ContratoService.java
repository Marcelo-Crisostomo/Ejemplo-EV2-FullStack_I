package cl.duoc.vientosur.contratos.service;

import cl.duoc.vientosur.contratos.dto.ContratoDto;
import cl.duoc.vientosur.contratos.exception.BusinessException;
import cl.duoc.vientosur.contratos.exception.ResourceNotFoundException;
import cl.duoc.vientosur.contratos.model.Contrato;
import cl.duoc.vientosur.contratos.repository.ContratoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - ContratoService
 *
 * Pertenece a la capa SERVICE del patron CSR. Concentra la LOGICA DE NEGOCIO:
 * unicidad de numero de contrato, validacion de fechas, y sobre todo la
 * REGLA R4 (no superar el contrato PPA).
 *
 * REGLA DE ORO:
 *  - El Service NO sabe de HTTP. Recibe DTOs/objetos de dominio y devuelve
 *    objetos de dominio. Cuando algo va mal, lanza ResourceNotFoundException
 *    o BusinessException; el GlobalExceptionHandler los traduce a 404 o 422.
 *
 * REGLA R4 - "no superar el contrato PPA":
 *  - Cada contrato tiene un cupo mensual: energiaComprometidaMwhMensual.
 *  - El Service mantiene un acumulado del consumo del periodo:
 *    energiaConsumidaMwhPeriodo.
 *  - SALDO disponible = comprometidoMensual - consumidoPeriodo.
 *  - Cuando ms-facturacion envia un PATCH /{id}/consumo con N MWh, el
 *    Service verifica que (consumido + N) <= comprometido. Si no, lanza
 *    BusinessException (HTTP 422) y la facturacion se aborta.
 *  - Esto previene que la empresa facture mas energia que la comprometida
 *    contractualmente, lo cual generaria conflictos legales.
 *
 * INYECCION POR CONSTRUCTOR:
 *  - Spring inyecta automaticamente ContratoRepository.
 *  - Permite declararlo final (inmutable) y facilita los tests unitarios
 *    pasando un mock por constructor sin levantar Spring.
 *
 * LOGS SLF4J:
 *  - log.info("...{}...", parametro) es mas eficiente que concatenar con +
 *    porque SLF4J solo evalua los placeholders si el nivel esta habilitado.
 */
@Service
public class ContratoService {

    private static final Logger log = LoggerFactory.getLogger(ContratoService.class);

    private final ContratoRepository repository;

    // Inyeccion por constructor (recomendado por Spring desde 4.3+).
    public ContratoService(ContratoRepository repository) { this.repository = repository; }

    /** Devuelve todos los contratos del sistema. */
    public List<Contrato> listar() { return repository.findAll(); }

    /**
     * Obtiene un contrato por id. Si no existe, lanza ResourceNotFoundException
     * que el GlobalExceptionHandler convertira a HTTP 404.
     */
    public Contrato obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Contrato no encontrado id=" + id));
    }

    /**
     * Busqueda por numero corporativo PPA-XXXX. Usado por ms-facturacion
     * cuando solo conoce la referencia humana del contrato.
     */
    public Contrato obtenerPorNumero(String numero) {
        return repository.findByNumeroContrato(numero)
                .orElseThrow(() -> new ResourceNotFoundException("Contrato no encontrado numero=" + numero));
    }

    /**
     * Crea un contrato nuevo. Aplica DOS reglas de negocio antes de guardar:
     *  1) numeroContrato unico (no se permite duplicar PPA-XXXX).
     *  2) fechaFin posterior a fechaInicio (coherencia temporal).
     * Si alguna falla, lanza BusinessException -> HTTP 422.
     *
     * El consumo del periodo se inicializa explicitamente en 0.0 para
     * que la R4 funcione desde el primer momento.
     */
    public Contrato crear(ContratoDto dto) {
        log.info("Creando contrato {}", dto.getNumeroContrato());

        // Validacion de unicidad por numero de contrato.
        if (repository.findByNumeroContrato(dto.getNumeroContrato()).isPresent()) {
            throw new BusinessException("Ya existe contrato con numero " + dto.getNumeroContrato());
        }

        // Validacion de coherencia de fechas.
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("fechaFin debe ser posterior a fechaInicio");
        }

        // Mapeo manual DTO -> Modelo. El consumo arranca en 0.0 (periodo limpio).
        // Si el cliente no envia estado, se asume "ACTIVO" (regla por defecto).
        Contrato c = new Contrato(null, dto.getNumeroContrato(), dto.getClienteRut(), dto.getClienteNombre(),
                dto.getFechaInicio(), dto.getFechaFin(), dto.getPrecioMwh(),
                dto.getEnergiaComprometidaMwhMensual(), 0.0,
                dto.getEstado() != null ? dto.getEstado() : "ACTIVO");
        return repository.save(c);
    }

    /**
     * Actualiza los datos de un contrato existente. Si no existe, lanza 404.
     * Nota: esta operacion NO toca el contador energiaConsumidaMwhPeriodo
     * (el consumo se administra solo via registrarConsumo y resetearPeriodo).
     */
    public Contrato actualizar(Long id, ContratoDto dto) {
        Contrato c = obtener(id);
        c.setNumeroContrato(dto.getNumeroContrato());
        c.setClienteRut(dto.getClienteRut());
        c.setClienteNombre(dto.getClienteNombre());
        c.setFechaInicio(dto.getFechaInicio());
        c.setFechaFin(dto.getFechaFin());
        c.setPrecioMwh(dto.getPrecioMwh());
        c.setEnergiaComprometidaMwhMensual(dto.getEnergiaComprometidaMwhMensual());
        // El estado solo se actualiza si viene en el DTO (PUT parcial).
        if (dto.getEstado() != null) c.setEstado(dto.getEstado());
        return repository.save(c);
    }

    /**
     * Elimina un contrato. Verifica antes que existe para devolver 404
     * explicito al cliente cuando el id no es valido.
     */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Contrato no encontrado id=" + id);
        repository.deleteById(id);
    }

    /**
     * R4 - Consulta del SALDO DISPONIBLE en MWh para el periodo.
     *
     * Es el endpoint que ms-facturacion llama via WebClient ANTES de emitir
     * una factura: GET /api/v1/contratos/{id}/saldo. La respuesta incluye:
     *   - comprometidoMensual: tope contractual.
     *   - consumidoPeriodo: lo que ya se ha consumido este mes.
     *   - saldoDisponible: cuanto queda por facturar.
     * Devuelve un Map para poder agregar campos sin romper el contrato.
     */
    public Map<String, Object> saldoDisponible(Long id) {
        Contrato c = obtener(id);
        // Calculo del saldo: tope - consumido. Puede llegar a 0, no negativo
        // (si fuera negativo significaria que la R4 ya fue violada).
        double saldo = c.getEnergiaComprometidaMwhMensual() - c.getEnergiaConsumidaMwhPeriodo();

        Map<String, Object> resp = new HashMap<>();
        resp.put("contratoId", c.getId());
        resp.put("numeroContrato", c.getNumeroContrato());
        resp.put("comprometidoMensual", c.getEnergiaComprometidaMwhMensual());
        resp.put("consumidoPeriodo", c.getEnergiaConsumidaMwhPeriodo());
        resp.put("saldoDisponible", saldo);
        resp.put("estado", c.getEstado());
        log.info("Saldo contrato {} = {} MWh", c.getNumeroContrato(), saldo);
        return resp;
    }

    /**
     * R4 - REGISTRA UN CONSUMO contra el contrato (corazon de la regla).
     *
     * Endpoint que ms-facturacion invoca via WebClient:
     *   PATCH /api/v1/contratos/{id}/consumo?mwhConsumidos=N
     *
     * VALIDACIONES:
     *  1) mwhConsumidos debe ser positivo (no se acepta consumo cero o negativo).
     *  2) El contrato debe estar ACTIVO (no SUSPENDIDO ni TERMINADO).
     *  3) (consumido + nuevo) NO puede superar el comprometido mensual.
     *     Si lo supera, se calcula el saldo restante y se reporta en el
     *     mensaje del 422 para que ms-facturacion sepa cuanto si podia facturar.
     *
     * Si todas pasan, suma al contador y persiste.
     * Esta operacion es la que protege a la empresa de facturar de mas.
     */
    public Contrato registrarConsumo(Long id, Double mwhConsumidos) {
        Contrato c = obtener(id);

        // Defensa frente a entradas invalidas desde ms-facturacion.
        if (mwhConsumidos == null || mwhConsumidos <= 0) {
            throw new BusinessException("La energia consumida debe ser positiva");
        }

        // Solo contratos ACTIVOS aceptan consumo.
        if (!"ACTIVO".equals(c.getEstado())) {
            throw new BusinessException("Contrato no esta ACTIVO, estado actual=" + c.getEstado());
        }

        // Calculo del nuevo total tras aplicar el consumo solicitado.
        double nuevoTotal = c.getEnergiaConsumidaMwhPeriodo() + mwhConsumidos;

        // R4 propiamente tal: comparar contra el tope mensual del contrato.
        if (nuevoTotal > c.getEnergiaComprometidaMwhMensual()) {
            // Se calcula el saldo restante para que el mensaje sea informativo.
            double saldo = c.getEnergiaComprometidaMwhMensual() - c.getEnergiaConsumidaMwhPeriodo();
            throw new BusinessException("R4 violada: el consumo " + mwhConsumidos
                    + " supera el saldo disponible " + saldo + " MWh del contrato " + c.getNumeroContrato());
        }

        // Pasa la regla -> se acumula el consumo y se persiste.
        c.setEnergiaConsumidaMwhPeriodo(nuevoTotal);
        log.info("Consumo registrado contrato {} +{} MWh, total periodo={}", c.getNumeroContrato(), mwhConsumidos, nuevoTotal);
        return repository.save(c);
    }

    /**
     * Reinicia el contador del periodo a 0.0. Se invoca al cierre del mes,
     * dejando el contrato listo para acumular el consumo del siguiente periodo.
     * En produccion lo dispararia un job programado (cron) el dia 1 de cada mes.
     */
    public Contrato resetearPeriodo(Long id) {
        Contrato c = obtener(id);
        c.setEnergiaConsumidaMwhPeriodo(0.0);
        log.info("Periodo reiniciado contrato {}", c.getNumeroContrato());
        return repository.save(c);
    }
}
