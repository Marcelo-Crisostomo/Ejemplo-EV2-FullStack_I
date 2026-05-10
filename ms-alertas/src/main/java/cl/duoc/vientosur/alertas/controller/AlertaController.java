package cl.duoc.vientosur.alertas.controller;

import cl.duoc.vientosur.alertas.dto.AlertaDto;
import cl.duoc.vientosur.alertas.model.Alerta;
import cl.duoc.vientosur.alertas.service.AlertaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER - AlertaController
 *
 * Capa CONTROLLER del patron CSR. Recibe peticiones HTTP, delega al Service
 * y devuelve una respuesta HTTP correcta. NO contiene logica de negocio.
 *
 * MAPEO DE ENDPOINTS:
 *  - GET    /api/v1/alertas                       -> listar todas
 *  - GET    /api/v1/alertas/{id}                  -> obtener una (404 si no existe)
 *  - GET    /api/v1/alertas/generador/{generadorId} -> filtrar por generador
 *  - GET    /api/v1/alertas/estado/{estado}       -> filtrar por ABIERTA/CERRADA
 *  - POST   /api/v1/alertas                       -> crear (201 Created)
 *  - PUT    /api/v1/alertas/{id}                  -> actualizar
 *  - PATCH  /api/v1/alertas/{id}/cerrar           -> cerrar (transicion de estado)
 *  - DELETE /api/v1/alertas/{id}                  -> eliminar (204 No Content)
 *
 * POR QUE PATCH PARA CERRAR:
 *  - PUT representa "reemplazar todo el recurso"; PATCH es "actualizar
 *    parcialmente o transicionar a un nuevo estado". Cerrar una alerta es
 *    una transicion de estado puntual, por lo que PATCH es semanticamente
 *    mas correcto.
 *
 * SEGURIDAD:
 *  - Los GET son publicos (configurado en SecurityConfig).
 *  - POST/PUT/PATCH/DELETE requieren autenticacion HTTP Basic.
 */
@RestController
@RequestMapping("/api/v1/alertas")
public class AlertaController {

    private final AlertaService service;

    // Inyeccion por constructor del servicio.
    public AlertaController(AlertaService service) { this.service = service; }

    /** GET /api/v1/alertas - lista todas las alertas. Endpoint publico. */
    @GetMapping
    public ResponseEntity<List<Alerta>> listar() { return ResponseEntity.ok(service.listar()); }

    /** GET /api/v1/alertas/{id} - obtiene una alerta. 404 si no existe. */
    @GetMapping("/{id}")
    public ResponseEntity<Alerta> obtener(@PathVariable Long id) { return ResponseEntity.ok(service.obtener(id)); }

    /** GET /api/v1/alertas/generador/{generadorId} - alertas asociadas a un generador. */
    @GetMapping("/generador/{generadorId}")
    public ResponseEntity<List<Alerta>> porGenerador(@PathVariable Long generadorId) {
        return ResponseEntity.ok(service.porGenerador(generadorId));
    }

    /** GET /api/v1/alertas/estado/{estado} - filtra por ABIERTA o CERRADA. */
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Alerta>> porEstado(@PathVariable String estado) {
        return ResponseEntity.ok(service.porEstado(estado));
    }

    /**
     * POST /api/v1/alertas - crea una nueva alerta.
     *
     * @Valid dispara las validaciones del AlertaDto. Si fallan, el handler
     * global responde 400 con detalles. Si tienen exito, el Service la crea
     * en estado ABIERTA y devolvemos 201 Created (convencion REST).
     */
    @PostMapping
    public ResponseEntity<Alerta> crear(@Valid @RequestBody AlertaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    /** PUT /api/v1/alertas/{id} - actualiza datos editables (tipo, descripcion, severidad). */
    @PutMapping("/{id}")
    public ResponseEntity<Alerta> actualizar(@PathVariable Long id, @Valid @RequestBody AlertaDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * PATCH /api/v1/alertas/{id}/cerrar - transiciona la alerta a CERRADA.
     * Se usa PATCH porque es un cambio de estado parcial, no un reemplazo
     * completo del recurso. Si ya estaba cerrada, el service responde 422.
     */
    @PatchMapping("/{id}/cerrar")
    public ResponseEntity<Alerta> cerrar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cerrar(id));
    }

    /**
     * DELETE /api/v1/alertas/{id} - elimina una alerta.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
