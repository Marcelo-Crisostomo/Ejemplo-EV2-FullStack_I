package cl.duoc.vientosur.contratos.controller;

import cl.duoc.vientosur.contratos.dto.ContratoDto;
import cl.duoc.vientosur.contratos.model.Contrato;
import cl.duoc.vientosur.contratos.service.ContratoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * CONTROLLER - ContratoController
 *
 * Pertenece a la capa CONTROLLER del patron CSR. Su unica responsabilidad
 * es recibir peticiones HTTP, delegar al Service y devolver la respuesta
 * con el codigo HTTP correcto.
 *
 * REGLA DE ORO:
 *  - El Controller NO contiene logica de negocio. NO accede al repositorio.
 *  - Solo: recibe -> valida (con @Valid) -> llama al Service -> arma
 *    ResponseEntity con el status adecuado.
 *
 * MAPEO DE METODOS HTTP -> ENDPOINTS:
 *  - GET    /api/v1/contratos                  -> listar()           -> 200 OK
 *  - GET    /api/v1/contratos/{id}             -> obtener(id)        -> 200 | 404
 *  - GET    /api/v1/contratos/numero/{numero}  -> obtenerPorNumero() -> 200 | 404
 *  - GET    /api/v1/contratos/{id}/saldo       -> saldo(id)          -> 200 | 404 (R4)
 *  - POST   /api/v1/contratos                  -> crear(dto)         -> 201 | 400 | 422
 *  - PUT    /api/v1/contratos/{id}             -> actualizar(...)    -> 200 | 404
 *  - PATCH  /api/v1/contratos/{id}/consumo     -> registrarConsumo() -> 200 | 422 (R4)
 *  - PATCH  /api/v1/contratos/{id}/reset-periodo -> reset(id)        -> 200 | 404
 *  - DELETE /api/v1/contratos/{id}             -> eliminar(id)       -> 204 | 404
 *
 * INTEGRACION CON OTROS MS:
 *  - ms-facturacion consume GET /{id}/saldo (consulta saldo R4) y
 *    PATCH /{id}/consumo (descuento atomico) via WebClient.
 *
 * RESPONSEENTITY:
 *  - Permite controlar codigo HTTP, headers y body. Es obligatorio segun
 *    la rubrica de la EV2.
 */
@RestController
@RequestMapping("/api/v1/contratos")
public class ContratoController {

    private final ContratoService service;

    // Inyeccion por constructor del service.
    public ContratoController(ContratoService service) { this.service = service; }

    /** GET /api/v1/contratos - lista todos los contratos PPA. */
    @GetMapping
    public ResponseEntity<List<Contrato>> listar() { return ResponseEntity.ok(service.listar()); }

    /**
     * GET /api/v1/contratos/{id} - obtiene un contrato por id.
     * @PathVariable extrae el id desde la URL. Si no existe -> 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Contrato> obtener(@PathVariable Long id) { return ResponseEntity.ok(service.obtener(id)); }

    /**
     * GET /api/v1/contratos/numero/{numero} - busca por numero corporativo (PPA-XXXX).
     * Util cuando el cliente o ms-facturacion conoce el numero pero no el id interno.
     */
    @GetMapping("/numero/{numero}")
    public ResponseEntity<Contrato> obtenerPorNumero(@PathVariable String numero) {
        return ResponseEntity.ok(service.obtenerPorNumero(numero));
    }

    /**
     * GET /api/v1/contratos/{id}/saldo - R4: devuelve el saldo disponible
     * del contrato (comprometido - consumido).
     *
     * ENDPOINT CONSUMIDO POR ms-facturacion via WebClient antes de emitir
     * una factura para validar que aun hay cupo.
     */
    @GetMapping("/{id}/saldo")
    public ResponseEntity<Map<String, Object>> saldo(@PathVariable Long id) {
        return ResponseEntity.ok(service.saldoDisponible(id));
    }

    /**
     * POST /api/v1/contratos - crea un nuevo contrato.
     * @Valid dispara las validaciones del DTO. @RequestBody mapea el JSON
     * a ContratoDto. Devuelve 201 Created por convencion REST.
     */
    @PostMapping
    public ResponseEntity<Contrato> crear(@Valid @RequestBody ContratoDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    /** PUT /api/v1/contratos/{id} - actualiza el contrato completo. */
    @PutMapping("/{id}")
    public ResponseEntity<Contrato> actualizar(@PathVariable Long id, @Valid @RequestBody ContratoDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * PATCH /api/v1/contratos/{id}/consumo?mwhConsumidos=N - R4.
     *
     * Registra un consumo contra el contrato. Si excede el saldo, el Service
     * lanza BusinessException y se responde 422.
     *
     * USO PRIMARIO: ms-facturacion llama este endpoint via WebClient para
     * descontar la energia facturada del cupo PPA del cliente.
     */
    @PatchMapping("/{id}/consumo")
    public ResponseEntity<Contrato> registrarConsumo(@PathVariable Long id, @RequestParam Double mwhConsumidos) {
        return ResponseEntity.ok(service.registrarConsumo(id, mwhConsumidos));
    }

    /**
     * PATCH /api/v1/contratos/{id}/reset-periodo - reinicia el contador
     * de consumo. En produccion lo dispararia un cron mensual.
     */
    @PatchMapping("/{id}/reset-periodo")
    public ResponseEntity<Contrato> reset(@PathVariable Long id) {
        return ResponseEntity.ok(service.resetearPeriodo(id));
    }

    /**
     * DELETE /api/v1/contratos/{id} - elimina un contrato.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
