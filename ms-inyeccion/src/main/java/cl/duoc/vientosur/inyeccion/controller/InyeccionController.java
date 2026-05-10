package cl.duoc.vientosur.inyeccion.controller;

import cl.duoc.vientosur.inyeccion.dto.InyeccionDto;
import cl.duoc.vientosur.inyeccion.model.Inyeccion;
import cl.duoc.vientosur.inyeccion.service.InyeccionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER - InyeccionController
 *
 * Pertenece a la capa CONTROLLER del patron CSR. Recibe peticiones HTTP,
 * delega al Service y devuelve la respuesta con el codigo HTTP correcto.
 *
 * REGLA DE ORO:
 *  - El Controller NO contiene logica de negocio. NO accede al repositorio.
 *  - Solo: recibe -> valida (con @Valid) -> llama al Service -> arma
 *    ResponseEntity con el status adecuado.
 *
 * MAPEO DE METODOS HTTP -> ENDPOINTS:
 *  - GET    /api/v1/inyecciones                                       -> listar()
 *  - GET    /api/v1/inyecciones/{id}                                  -> obtener(id)
 *  - GET    /api/v1/inyecciones/periodo/{periodo}                     -> porPeriodo()
 *  - GET    /api/v1/inyecciones/planta/{plantaId}/periodo/{periodo}   -> porPlantaPeriodo()
 *  - POST   /api/v1/inyecciones                                       -> registrar(dto)  -> 201 | 400 | 422
 *  - PUT    /api/v1/inyecciones/{id}                                  -> actualizar()
 *  - PATCH  /api/v1/inyecciones/{id}/reportar-cen                     -> reportarCEN(id) -> 200 | 422
 *  - DELETE /api/v1/inyecciones/{id}                                  -> eliminar(id)    -> 204
 *
 * COMUNICACION CON OTROS MS:
 *  - Al crear una inyeccion (POST), el Service consultara via WebClient a
 *    ms-telemetria para validar que el generador tenga lecturas (R1).
 *
 * RESPONSEENTITY: obligatorio segun la rubrica EV2 para controlar
 * codigo HTTP, headers y body de la respuesta.
 */
@RestController
@RequestMapping("/api/v1/inyecciones")
public class InyeccionController {

    private final InyeccionService service;

    // Inyeccion por constructor del service.
    public InyeccionController(InyeccionService service) { this.service = service; }

    /** GET /api/v1/inyecciones - lista todas las inyecciones registradas. */
    @GetMapping
    public ResponseEntity<List<Inyeccion>> listar() { return ResponseEntity.ok(service.listar()); }

    /** GET /api/v1/inyecciones/{id} - obtiene una inyeccion por id. */
    @GetMapping("/{id}")
    public ResponseEntity<Inyeccion> obtener(@PathVariable Long id) { return ResponseEntity.ok(service.obtener(id)); }

    /**
     * GET /api/v1/inyecciones/periodo/{periodo} - filtra por periodo (YYYY-MM).
     * Ej: /api/v1/inyecciones/periodo/2026-04 devuelve las inyecciones de abril 2026.
     */
    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<List<Inyeccion>> porPeriodo(@PathVariable String periodo) {
        return ResponseEntity.ok(service.porPeriodo(periodo));
    }

    /**
     * GET /api/v1/inyecciones/planta/{plantaId}/periodo/{periodo} - filtra por
     * planta y periodo. Util para auditar la generacion de una planta especifica.
     */
    @GetMapping("/planta/{plantaId}/periodo/{periodo}")
    public ResponseEntity<List<Inyeccion>> porPlantaPeriodo(@PathVariable Long plantaId, @PathVariable String periodo) {
        return ResponseEntity.ok(service.porPlantaPeriodo(plantaId, periodo));
    }

    /**
     * POST /api/v1/inyecciones - registra una nueva inyeccion (estado PENDIENTE).
     *
     * @Valid dispara las validaciones del DTO. @RequestBody mapea el JSON a InyeccionDto.
     *
     * El Service ejecutara R1: validar telemetria via WebClient. Si el
     * generador no tiene lecturas, responde 422.
     *
     * Devuelve 201 Created por convencion REST cuando se crea un recurso.
     */
    @PostMapping
    public ResponseEntity<Inyeccion> registrar(@Valid @RequestBody InyeccionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
    }

    /** PUT /api/v1/inyecciones/{id} - actualiza datos de la inyeccion (no el estado). */
    @PutMapping("/{id}")
    public ResponseEntity<Inyeccion> actualizar(@PathVariable Long id, @Valid @RequestBody InyeccionDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * PATCH /api/v1/inyecciones/{id}/reportar-cen - cambia estado a REPORTADO_CEN.
     *
     * Es una operacion de TRANSICION DE ESTADO (PENDIENTE -> REPORTADO_CEN).
     * Si ya estaba reportada, el Service lanza 422 para evitar doble reporte.
     */
    @PatchMapping("/{id}/reportar-cen")
    public ResponseEntity<Inyeccion> reportarCEN(@PathVariable Long id) {
        return ResponseEntity.ok(service.reportarCEN(id));
    }

    /**
     * DELETE /api/v1/inyecciones/{id} - elimina una inyeccion.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
