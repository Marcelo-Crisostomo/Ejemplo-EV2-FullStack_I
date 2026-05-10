package cl.duoc.vientosur.facturacion.service;

import cl.duoc.vientosur.facturacion.client.ContratosClient;
import cl.duoc.vientosur.facturacion.dto.FacturaDto;
import cl.duoc.vientosur.facturacion.exception.BusinessException;
import cl.duoc.vientosur.facturacion.exception.ResourceNotFoundException;
import cl.duoc.vientosur.facturacion.model.Factura;
import cl.duoc.vientosur.facturacion.repository.FacturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - FacturacionService
 *
 * Capa SERVICE del patron CSR. Aqui vive la LOGICA DE NEGOCIO de
 * facturacion: validar contrato, calcular subtotal/IVA/total, generar
 * folio y persistir.
 *
 * REGLA R4 - "no superar el contrato PPA":
 *  - Un contrato PPA tiene un total de energia comprometida (energiaTotal)
 *    y un consumo acumulado por las facturas previas. La energia restante
 *    es: saldo = energiaTotal - consumoAcumulado.
 *  - Una nueva factura NO puede pedir mas MWh que el saldo disponible.
 *
 * POR QUE LA REGLA R4 VIVE EN ms-contratos, NO AQUI:
 *  - ms-contratos es el "single source of truth" del estado del contrato:
 *    el conoce su saldo actual y es responsable de mantenerlo consistente.
 *  - ms-facturacion solo CONSULTA y REGISTRA consumo. Si dos facturas se
 *    emiten en paralelo, ms-contratos garantiza que el saldo nunca quede
 *    negativo (control centralizado).
 *  - Si replicaramos la regla aqui, tendriamos dos fuentes de verdad y
 *    riesgo de inconsistencia (¿quien valida primero, quien actualiza?).
 *  - Conclusion: cada microservicio es DUENIO de su dominio. ms-facturacion
 *    delega la validacion R4 al MS responsable.
 *
 * FLUJO DEL METODO emitir(FacturaDto):
 *  1. Llamar a ms-contratos GET /api/v1/contratos/{id} para obtener el
 *     contrato (precio, numero, cliente, estado).
 *  2. Validar que el contrato exista y este ACTIVO.
 *  3. Calcular subtotal = mwhFacturados * precioMwh.
 *  4. Calcular IVA = subtotal * 0.19 (tasa tributaria chilena).
 *  5. Calcular total = subtotal + iva.
 *  6. Llamar a ms-contratos PATCH /api/v1/contratos/{id}/consumo para
 *     registrar el consumo. Si el consumo excede el saldo del contrato,
 *     ms-contratos responde 422 y el ContratosClient lanza BusinessException
 *     -> la factura NO se emite y el cliente recibe 422 con el saldo
 *     disponible en el mensaje.
 *  7. Persistir la factura con folio unico ("F-" + millis).
 *
 * IMPORTANTE: el orden importa. Solo registramos consumo en el paso 6
 * cuando ya validamos el contrato. Y solo persistimos la factura en el
 * paso 7 cuando ms-contratos confirmo el consumo. Esto asegura que no
 * queden facturas "fantasma" sin consumo registrado.
 */
@Service
public class FacturacionService {

    private static final Logger log = LoggerFactory.getLogger(FacturacionService.class);

    // Tasa de IVA chilena. Constante porque es regla tributaria, no parametro.
    private static final double IVA = 0.19;

    private final FacturaRepository repository;
    private final ContratosClient contratosClient;

    // Inyeccion por constructor: el Service depende del repositorio local
    // y del cliente HTTP que habla con ms-contratos.
    public FacturacionService(FacturaRepository repository, ContratosClient contratosClient) {
        this.repository = repository;
        this.contratosClient = contratosClient;
    }

    /** Lista todas las facturas. Operacion simple, sin reglas de negocio. */
    public List<Factura> listar() { return repository.findAll(); }

    /**
     * Obtiene una factura por id. Si no existe, lanza
     * ResourceNotFoundException (HTTP 404 via GlobalExceptionHandler).
     */
    public Factura obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada id=" + id));
    }

    /** Lista las facturas asociadas a un contrato (historial del PPA). */
    public List<Factura> porContrato(Long c) { return repository.findByContratoId(c); }

    /**
     * EMISION DE FACTURA - corazon del MS.
     *
     * Implementa el flujo descrito en el JavaDoc de la clase. Coordina
     * 2 llamadas remotas a ms-contratos (GET + PATCH) y, si todas exitas,
     * persiste la factura.
     */
    public Factura emitir(FacturaDto dto) {
        log.info("Emitiendo factura contratoId={} periodo={} mwh={}",
                dto.getContratoId(), dto.getPeriodo(), dto.getMwhFacturados());

        // PASO 1: pedir el contrato a ms-contratos via WebClient.
        // El Map contiene los campos del contrato deserializados del JSON.
        Map<String, Object> contrato = contratosClient.obtenerContrato(dto.getContratoId());
        // Si el cliente devolvio null, ms-contratos no respondio o devolvio 404.
        if (contrato == null) {
            // 422 Unprocessable Entity: la peticion es valida pero no se
            // puede emitir la factura por falta de contrato.
            throw new BusinessException("Contrato " + dto.getContratoId() + " no existe o ms-contratos no disponible");
        }
        // PASO 2: validar el estado del contrato. Solo facturamos contra
        // contratos ACTIVO (no FINALIZADO ni CANCELADO).
        if (!"ACTIVO".equals(contrato.get("estado"))) {
            throw new BusinessException("R4: contrato " + contrato.get("numeroContrato") + " no esta ACTIVO");
        }
        // Extraemos los datos del contrato. Como el Map vino de JSON, los
        // numeros llegan como Number genericos -> hay que castear.
        Double precio = ((Number) contrato.get("precioMwh")).doubleValue();
        // Datos que se denormalizan en la factura (snapshot inmutable).
        String numeroContrato = (String) contrato.get("numeroContrato");
        String clienteNombre = (String) contrato.get("clienteNombre");

        // PASO 3 (R4): registrar consumo en ms-contratos.
        // Aqui es donde ms-contratos aplica la regla "no superar saldo":
        //  - Si el consumo cabe, descuenta y devuelve 200.
        //  - Si excede, responde 422 con el saldo disponible -> el client
        //    transforma esa respuesta en BusinessException y aborta el
        //    flujo ANTES de persistir. La factura no se emite.
        contratosClient.registrarConsumo(dto.getContratoId(), dto.getMwhFacturados());

        // PASO 4-5-6: calculo monetario.
        // subtotal: lo que se factura sin impuestos.
        double subtotal = precio * dto.getMwhFacturados();
        // iva: 19% sobre el subtotal (regla tributaria chilena).
        double iva = subtotal * IVA;
        // total: lo que paga el cliente.
        double total = subtotal + iva;
        // Folio unico basado en epoch millis. En produccion se usaria un
        // contador correlativo por empresa. Para academico esto basta.
        String folio = "F-" + System.currentTimeMillis();

        // PASO 7: persistir la factura. Estado inicial: EMITIDA.
        Factura f = new Factura(null, folio, dto.getContratoId(), numeroContrato, clienteNombre,
                dto.getPeriodo(), dto.getMwhFacturados(), precio, subtotal, iva, total,
                LocalDate.now(), "EMITIDA");
        Factura guardada = repository.save(f);
        log.info("Factura emitida folio={} total=${} (CLP)", folio, total);
        return guardada;
    }

    /**
     * Anula una factura existente.
     * Idempotencia parcial: si ya esta ANULADA, lanza 422 (evita anular dos
     * veces y no podemos asumir que sea seguro hacerlo silenciosamente).
     *
     * Nota academica: en un sistema real, anular una factura tambien
     * deberia REVERTIR el consumo en ms-contratos (PATCH negativo o
     * endpoint /reversar). Aqui se omite por simplicidad.
     */
    public Factura anular(Long id) {
        Factura f = obtener(id);
        if ("ANULADA".equals(f.getEstado())) throw new BusinessException("Factura " + id + " ya esta ANULADA");
        f.setEstado("ANULADA");
        log.info("Factura id={} anulada", id);
        return repository.save(f);
    }

    /**
     * Elimina una factura. Si no existe, lanza 404.
     * Validamos antes de borrar para que el cliente reciba feedback claro
     * cuando intenta eliminar un id inexistente.
     */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Factura no encontrada id=" + id);
        repository.deleteById(id);
    }
}
