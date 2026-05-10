package cl.duoc.vientosur.facturacion.controller;

import cl.duoc.vientosur.facturacion.dto.FacturaDto;
import cl.duoc.vientosur.facturacion.model.Factura;
import cl.duoc.vientosur.facturacion.service.FacturacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER - FacturaController
 *
 * Capa CONTROLLER del patron CSR. Recibe peticiones HTTP, delega al
 * Service y arma la respuesta. NO tiene logica de negocio.
 *
 * RUTA BASE: /api/v1/facturas (puerto 8090).
 *
 * MAPEO DE METODOS HTTP:
 *  - GET    /api/v1/facturas                       -> listar             -> 200
 *  - GET    /api/v1/facturas/{id}                  -> obtener una        -> 200 | 404
 *  - GET    /api/v1/facturas/contrato/{contratoId} -> historial por PPA  -> 200
 *  - POST   /api/v1/facturas                       -> emitir factura     -> 201 | 400 | 422
 *  - PATCH  /api/v1/facturas/{id}/anular           -> anular factura     -> 200 | 404 | 422
 *  - DELETE /api/v1/facturas/{id}                  -> eliminar           -> 204 | 404
 *
 * NOTA SOBRE 422 EN POST:
 *  - 400 cuando los campos del DTO fallan validacion (formato, vacios).
 *  - 422 cuando el contrato no existe, no esta ACTIVO, o cuando se viola
 *    la R4 (consumo excede el saldo del PPA). En este ultimo caso, la
 *    excepcion proviene de ms-contratos y este MS solo la propaga.
 *
 * SEGURIDAD (ver SecurityConfig):
 *  - GET requiere estar autenticado (USER u ADMIN).
 *  - POST/PATCH/DELETE requiere ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/v1/facturas")
public class FacturaController {

    private final FacturacionService service;

    // Inyeccion por constructor del servicio.
    public FacturaController(FacturacionService service) { this.service = service; }

    /** GET /api/v1/facturas - lista todas las facturas emitidas. */
    @GetMapping
    public ResponseEntity<List<Factura>> listar() { return ResponseEntity.ok(service.listar()); }

    /**
     * GET /api/v1/facturas/{id} - obtiene una factura puntual.
     * Si no existe, el Service lanza ResourceNotFoundException -> 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Factura> obtener(@PathVariable Long id) { return ResponseEntity.ok(service.obtener(id)); }

    /**
     * GET /api/v1/facturas/contrato/{contratoId} - historial de facturas
     * de un contrato PPA. Util para mostrar al cliente cuanto se le ha
     * facturado del PPA contratado.
     */
    @GetMapping("/contrato/{contratoId}")
    public ResponseEntity<List<Factura>> porContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.porContrato(contratoId));
    }

    /**
     * POST /api/v1/facturas - emite una nueva factura.
     *
     * @Valid dispara las validaciones del FacturaDto (campos obligatorios,
     * positivos, formato del periodo). Si fallan -> 400.
     *
     * El service ejecuta el flujo completo: validar contrato en ms-contratos,
     * calcular subtotal/IVA/total, registrar consumo (R4), persistir.
     *
     * Convencion REST: la creacion exitosa devuelve 201 Created (no 200).
     */
    @PostMapping
    public ResponseEntity<Factura> emitir(@Valid @RequestBody FacturaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.emitir(dto));
    }

    /**
     * PATCH /api/v1/facturas/{id}/anular - cambia el estado de la factura
     * a ANULADA.
     *
     * Usamos PATCH porque no estamos reemplazando la factura completa,
     * solo modificando un campo (estado). Si ya estaba ANULADA -> 422.
     */
    @PatchMapping("/{id}/anular")
    public ResponseEntity<Factura> anular(@PathVariable Long id) {
        return ResponseEntity.ok(service.anular(id));
    }

    /**
     * DELETE /api/v1/facturas/{id} - elimina la factura.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
