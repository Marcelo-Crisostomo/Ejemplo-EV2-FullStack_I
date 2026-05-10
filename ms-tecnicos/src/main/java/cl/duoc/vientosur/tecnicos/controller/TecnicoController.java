package cl.duoc.vientosur.tecnicos.controller;

import cl.duoc.vientosur.tecnicos.dto.TecnicoDto;
import cl.duoc.vientosur.tecnicos.model.Tecnico;
import cl.duoc.vientosur.tecnicos.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * CONTROLLER - TecnicoController
 *
 * Capa CONTROLLER del patron CSR. Recibe peticiones HTTP, delega al Service
 * y devuelve respuestas HTTP. Sin logica de negocio.
 *
 * MAPEO DE ENDPOINTS:
 *  - GET    /api/v1/tecnicos                                  -> listar
 *  - GET    /api/v1/tecnicos/{id}                             -> obtener
 *  - GET    /api/v1/tecnicos/planta/{plantaId}                -> filtrar por planta
 *  - GET    /api/v1/tecnicos/{id}/certificacion-vigente       -> R5 (vigencia)  *publico*
 *  - GET    /api/v1/tecnicos/{id}/elegibilidad/{tipoPlanta}   -> R5 (elegible)  *publico*
 *  - POST   /api/v1/tecnicos                                  -> crear
 *  - PUT    /api/v1/tecnicos/{id}                             -> actualizar
 *  - DELETE /api/v1/tecnicos/{id}                             -> eliminar
 *
 * ENDPOINTS PUBLICOS DE ELEGIBILIDAD (PARA REVISAR EN LA DEFENSA):
 *  Los endpoints /certificacion-vigente y /elegibilidad/{tipo} estan
 *  marcados como PUBLICOS en SecurityConfig (no requieren auth). La razon
 *  es que ms-mantencion debe consultarlos via WebClient para aplicar la
 *  regla R5 antes de aceptar una mantencion.
 *
 *  Esto es un EJEMPLO CLASICO de "endpoint de validacion cross-service":
 *  un MS (mantencion) consulta a otro (tecnicos) para validar reglas que
 *  cruzan dominios. Mantenerlos publicos simplifica la integracion entre
 *  servicios internos.
 *
 *  En un escenario productivo se podrian proteger con:
 *    - mTLS entre microservicios (autenticacion mutua por certificado).
 *    - API Key compartida entre MS internos.
 *    - Tokens de servicio (OAuth2 client_credentials).
 *  Para el alcance academico, dejarlos publicos es suficiente y permite
 *  demostrar el flujo completo sin autenticar el WebClient.
 */
@RestController
@RequestMapping("/api/v1/tecnicos")
public class TecnicoController {

    private final TecnicoService service;
    public TecnicoController(TecnicoService service) { this.service = service; }

    /** GET /api/v1/tecnicos - lista todos los tecnicos. */
    @GetMapping
    public ResponseEntity<List<Tecnico>> listar() { return ResponseEntity.ok(service.listar()); }

    /** GET /api/v1/tecnicos/{id} - obtiene un tecnico. 404 si no existe. */
    @GetMapping("/{id}")
    public ResponseEntity<Tecnico> obtener(@PathVariable Long id) { return ResponseEntity.ok(service.obtener(id)); }

    /** GET /api/v1/tecnicos/planta/{plantaId} - tecnicos asignados a una planta. */
    @GetMapping("/planta/{plantaId}")
    public ResponseEntity<List<Tecnico>> porPlanta(@PathVariable Long plantaId) {
        return ResponseEntity.ok(service.porPlanta(plantaId));
    }

    /**
     * GET /api/v1/tecnicos/{id}/certificacion-vigente - ENDPOINT R5 (vigencia).
     *
     * PUBLICO. Lo consume ms-mantencion via WebClient sin autenticarse.
     * Devuelve un Map con: tecnicoId, rut, certificacionesTipoPlanta,
     * fechaExpiracion, vigente (boolean).
     *
     * Es un "subset" de elegibilidad: solo verifica el (b) de R5.
     */
    @GetMapping("/{id}/certificacion-vigente")
    public ResponseEntity<Map<String, Object>> certificacionVigente(@PathVariable Long id) {
        return ResponseEntity.ok(service.certificacionVigente(id));
    }

    /**
     * GET /api/v1/tecnicos/{id}/elegibilidad/{tipoPlanta} - ENDPOINT R5 COMPLETO.
     *
     * PUBLICO. Lo consume ms-mantencion antes de asignar al tecnico.
     *
     * Devuelve un Map con: tecnicoId, tipoPlanta, tieneCertificacion,
     * certificacionVigente, disponible, elegible (boolean), motivo (si !elegible).
     *
     * Ejemplo de uso desde Postman:
     *   GET /api/v1/tecnicos/4/elegibilidad/EOLICA
     *   -> { "elegible": false, "motivo": "Certificacion vencida", ... }
     *
     * Ejemplo de uso desde ms-mantencion (pseudocodigo WebClient):
     *   webClient.get()
     *            .uri("/api/v1/tecnicos/{id}/elegibilidad/{tipo}", id, tipo)
     *            .retrieve()
     *            .bodyToMono(Map.class);
     */
    @GetMapping("/{id}/elegibilidad/{tipoPlanta}")
    public ResponseEntity<Map<String, Object>> elegibilidad(@PathVariable Long id, @PathVariable String tipoPlanta) {
        return ResponseEntity.ok(service.esElegible(id, tipoPlanta));
    }

    /**
     * POST /api/v1/tecnicos - crea un nuevo tecnico (requiere ADMIN).
     * @Valid dispara las validaciones de TecnicoDto. 201 Created al exito.
     */
    @PostMapping
    public ResponseEntity<Tecnico> crear(@Valid @RequestBody TecnicoDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    /** PUT /api/v1/tecnicos/{id} - actualiza un tecnico (requiere ADMIN). */
    @PutMapping("/{id}")
    public ResponseEntity<Tecnico> actualizar(@PathVariable Long id, @Valid @RequestBody TecnicoDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * DELETE /api/v1/tecnicos/{id} - elimina un tecnico (requiere ADMIN).
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
