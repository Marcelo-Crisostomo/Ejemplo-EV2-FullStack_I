package cl.duoc.vientosur.mantencion.controller;

import cl.duoc.vientosur.mantencion.dto.OrdenMantencionDto;
import cl.duoc.vientosur.mantencion.model.OrdenMantencion;
import cl.duoc.vientosur.mantencion.service.MantencionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER - MantencionController
 *
 * Capa CONTROLLER del patron CSR. Su unica responsabilidad es recibir
 * peticiones HTTP, delegar al Service y devolver la respuesta.
 *
 * REGLA DE ORO:
 *  - El Controller NO contiene logica de negocio. NO accede al
 *    repositorio. NO hace IF para reglas de dominio.
 *  - Solo: recibe -> valida (con @Valid) -> llama al Service -> arma
 *    ResponseEntity con el codigo HTTP correcto.
 *  - Toda la complejidad de R2/R3/R5 vive en MantencionService.
 *
 * MAPEO DE METODOS HTTP (puerto 8085, base /api/v1/mantenciones):
 *  - GET    /api/v1/mantenciones                  -> listar()      -> 200
 *  - GET    /api/v1/mantenciones/{id}             -> obtener(id)   -> 200 | 404
 *  - GET    /api/v1/mantenciones/generador/{gid}  -> porGenerador  -> 200
 *  - GET    /api/v1/mantenciones/estado/{estado}  -> porEstado     -> 200
 *  - POST   /api/v1/mantenciones                  -> crear(dto)    -> 201 | 400 | 422
 *  - PUT    /api/v1/mantenciones/{id}             -> actualizar    -> 200 | 404
 *  - PATCH  /api/v1/mantenciones/{id}/iniciar     -> iniciar       -> 200 | 422 (R2)
 *  - PATCH  /api/v1/mantenciones/{id}/cerrar      -> cerrar        -> 200 | 422 (R2)
 *  - DELETE /api/v1/mantenciones/{id}             -> eliminar      -> 204 | 404
 *
 * USO DE PATCH PARA TRANSICIONES DE ESTADO:
 *  - PATCH es el verbo HTTP correcto para "modificacion parcial":
 *    cambiar el estado de una orden no es una sustitucion completa
 *    (eso seria PUT) sino una transicion controlada (iniciar/cerrar).
 *  - Cada PATCH dispara R2 (cambio de estado del generador) en el
 *    Service.
 *
 * VERSIONADO (v1):
 *  - El prefijo /v1 permite evolucionar el contrato sin romper a los
 *    clientes antiguos cuando se agregue /v2.
 */
@RestController
@RequestMapping("/api/v1/mantenciones")
public class MantencionController {

    private final MantencionService service;

    // Inyeccion por constructor del servicio.
    public MantencionController(MantencionService service) { this.service = service; }

    /** GET /api/v1/mantenciones - lista todas las ordenes. Endpoint publico. */
    @GetMapping
    public ResponseEntity<List<OrdenMantencion>> listar() { return ResponseEntity.ok(service.listar()); }

    /**
     * GET /api/v1/mantenciones/{id} - obtiene una orden puntual.
     * Si no existe, el Service lanza ResourceNotFoundException -> 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrdenMantencion> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    /** GET /api/v1/mantenciones/generador/{generadorId} - historial por generador. */
    @GetMapping("/generador/{generadorId}")
    public ResponseEntity<List<OrdenMantencion>> porGenerador(@PathVariable Long generadorId) {
        return ResponseEntity.ok(service.porGenerador(generadorId));
    }

    /** GET /api/v1/mantenciones/estado/{estado} - filtra por ACTIVA/EN_EJECUCION/CERRADA/BLOQUEADA_POR_STOCK. */
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<OrdenMantencion>> porEstado(@PathVariable String estado) {
        return ResponseEntity.ok(service.porEstado(estado));
    }

    /**
     * POST /api/v1/mantenciones - crea una nueva orden.
     *
     * El @Valid dispara las validaciones del DTO (formato). Despues, el
     * Service aplica R5 -> R3 -> R2 (logica de negocio que puede
     * lanzar BusinessException -> 422).
     *
     * Devolvemos 201 Created por convencion REST (recurso creado).
     */
    @PostMapping
    public ResponseEntity<OrdenMantencion> crear(@Valid @RequestBody OrdenMantencionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    /** PUT /api/v1/mantenciones/{id} - actualiza datos descriptivos de la orden. */
    @PutMapping("/{id}")
    public ResponseEntity<OrdenMantencion> actualizar(@PathVariable Long id, @Valid @RequestBody OrdenMantencionDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * PATCH /api/v1/mantenciones/{id}/iniciar - transicion ACTIVA -> EN_EJECUCION.
     * Dispara R2 confirmando que el generador este FUERA_DE_SERVICIO.
     */
    @PatchMapping("/{id}/iniciar")
    public ResponseEntity<OrdenMantencion> iniciar(@PathVariable Long id) {
        return ResponseEntity.ok(service.iniciar(id));
    }

    /**
     * PATCH /api/v1/mantenciones/{id}/cerrar - transicion -> CERRADA.
     * Dispara R2 inverso: el generador vuelve a OPERATIVO.
     */
    @PatchMapping("/{id}/cerrar")
    public ResponseEntity<OrdenMantencion> cerrar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cerrar(id));
    }

    /**
     * DELETE /api/v1/mantenciones/{id} - elimina una orden.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
