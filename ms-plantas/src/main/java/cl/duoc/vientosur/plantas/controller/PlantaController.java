package cl.duoc.vientosur.plantas.controller;

import cl.duoc.vientosur.plantas.dto.PlantaDto;
import cl.duoc.vientosur.plantas.model.Planta;
import cl.duoc.vientosur.plantas.service.PlantaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER - PlantaController
 *
 * Pertenece a la capa CONTROLLER del patron CSR. Su unica responsabilidad
 * es recibir peticiones HTTP, delegar al Service y devolver la respuesta.
 *
 * REGLA DE ORO:
 *  - El Controller NO contiene logica de negocio. NO accede al repositorio
 *    directamente. NO hace IF para reglas de dominio.
 *  - Solo: recibe -> valida (con @Valid) -> llama al Service -> arma
 *    ResponseEntity con el codigo HTTP correcto.
 *
 * ANOTACIONES:
 *  - @RestController: combina @Controller + @ResponseBody. Todos los
 *    metodos retornan automaticamente JSON (no vistas HTML).
 *  - @RequestMapping("/api/v1/plantas"): prefijo comun para todos los
 *    endpoints de este controlador. La version (v1) facilita evolucionar
 *    la API sin romper a clientes antiguos.
 *
 * MAPEO DE METODOS HTTP:
 *  - GET    /api/v1/plantas        -> listar()        -> 200 OK
 *  - GET    /api/v1/plantas/{id}   -> obtener(id)     -> 200 OK | 404
 *  - POST   /api/v1/plantas        -> crear(dto)      -> 201 Created | 400 | 422
 *  - PUT    /api/v1/plantas/{id}   -> actualizar(...) -> 200 OK | 404
 *  - DELETE /api/v1/plantas/{id}   -> eliminar(id)    -> 204 No Content | 404
 *
 * RESPONSEENTITY:
 *  - Permite controlar codigo HTTP, headers y body de la respuesta.
 *  - Es OBLIGATORIO segun la rubrica.
 *
 * SEGURIDAD:
 *  - Los GET son publicos (configurado en SecurityConfig).
 *  - POST/PUT/DELETE requieren rol ADMIN (HTTP Basic con admin/1234).
 */
@RestController
@RequestMapping("/api/v1/plantas")
public class PlantaController {

    private static final Logger log = LoggerFactory.getLogger(PlantaController.class);

    private final PlantaService service;

    // Inyeccion por constructor del servicio.
    public PlantaController(PlantaService service) {
        this.service = service;
    }

    /** GET /api/v1/plantas - lista todas las plantas. Endpoint publico. */
    @GetMapping
    public ResponseEntity<List<Planta>> listar() {
        log.info("GET /api/v1/plantas");
        return ResponseEntity.ok(service.listar());
    }

    /**
     * GET /api/v1/plantas/{id} - obtiene una planta puntual.
     * @PathVariable extrae el id desde la URL.
     * Si no existe, el Service lanza 404 automaticamente.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Planta> obtener(@PathVariable Long id) {
        log.info("GET /api/v1/plantas/{}", id);
        return ResponseEntity.ok(service.obtener(id));
    }

    /** GET /api/v1/plantas/tipo/{tipoFuente} - filtra por EOLICA, FOTOVOLTAICA, etc. */
    @GetMapping("/tipo/{tipoFuente}")
    public ResponseEntity<List<Planta>> buscarPorTipo(@PathVariable String tipoFuente) {
        return ResponseEntity.ok(service.buscarPorTipo(tipoFuente));
    }

    /**
     * POST /api/v1/plantas - crea una nueva planta.
     *
     * @Valid dispara las validaciones declaradas en PlantaDto. Si fallan,
     * Spring lanza MethodArgumentNotValidException y el GlobalExceptionHandler
     * la traduce a 400 Bad Request con el detalle de cada campo.
     *
     * @RequestBody indica que el JSON del body se deserializa a PlantaDto.
     *
     * Devolvemos 201 Created (no 200) por convencion REST: cuando se crea
     * un recurso, se usa 201.
     */
    @PostMapping
    public ResponseEntity<Planta> crear(@Valid @RequestBody PlantaDto dto) {
        log.info("POST /api/v1/plantas con nombre={}", dto.getNombre());
        Planta creada = service.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /** PUT /api/v1/plantas/{id} - actualiza la planta completa. */
    @PutMapping("/{id}")
    public ResponseEntity<Planta> actualizar(@PathVariable Long id, @Valid @RequestBody PlantaDto dto) {
        log.info("PUT /api/v1/plantas/{}", id);
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * DELETE /api/v1/plantas/{id} - elimina una planta.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /api/v1/plantas/{}", id);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
