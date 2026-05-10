package cl.duoc.vientosur.generadores.controller;

import cl.duoc.vientosur.generadores.dto.GeneradorDto;
import cl.duoc.vientosur.generadores.model.Generador;
import cl.duoc.vientosur.generadores.service.GeneradorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * CONTROLLER - GeneradorController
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
 *  - @RequestMapping("/api/v1/generadores"): prefijo comun para todos los
 *    endpoints de este controlador. La version (v1) facilita evolucionar
 *    la API sin romper a clientes antiguos.
 *
 * MAPEO DE METODOS HTTP:
 *  - GET    /api/v1/generadores                 -> listar()        -> 200 OK
 *  - GET    /api/v1/generadores/{id}            -> obtener(id)     -> 200 | 404
 *  - GET    /api/v1/generadores/{id}/detalle    -> detalle(id)     -> 200 | 404
 *      (endpoint enriquecido: combina datos del generador con info de la
 *       planta consultada via WebClient al ms-plantas)
 *  - GET    /api/v1/generadores/planta/{id}     -> porPlanta(id)   -> 200
 *  - POST   /api/v1/generadores                 -> crear(dto)      -> 201 | 400 | 422
 *  - PUT    /api/v1/generadores/{id}            -> actualizar(...) -> 200 | 404
 *  - PATCH  /api/v1/generadores/{id}/estado     -> cambiarEstado() -> 200 | 404
 *  - DELETE /api/v1/generadores/{id}            -> eliminar(id)    -> 204 | 404
 *
 * RESPONSEENTITY:
 *  - Permite controlar codigo HTTP, headers y body de la respuesta.
 *  - Es OBLIGATORIO segun la rubrica.
 *
 * SEGURIDAD:
 *  - Los GET son publicos (configurado en SecurityConfig).
 *  - POST/PUT/PATCH/DELETE requieren autenticacion (HTTP Basic con admin/1234).
 */
@RestController
@RequestMapping("/api/v1/generadores")
public class GeneradorController {

    private final GeneradorService service;

    // Inyeccion por constructor del servicio.
    public GeneradorController(GeneradorService service) { this.service = service; }

    /** GET /api/v1/generadores - lista todos los generadores. Endpoint publico. */
    @GetMapping
    public ResponseEntity<List<Generador>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    /**
     * GET /api/v1/generadores/{id} - obtiene un generador puntual.
     * @PathVariable extrae el id desde la URL.
     * Si no existe, el Service lanza 404 automaticamente.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Generador> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    /**
     * GET /api/v1/generadores/{id}/detalle - endpoint ENRIQUECIDO.
     *
     * Devuelve el generador junto con los datos completos de la planta
     * a la que pertenece. La planta se obtiene haciendo una llamada
     * HTTP al ms-plantas (puerto 8081) via WebClient.
     *
     * Es el ejemplo de "comunicacion entre microservicios" exigido por
     * la rubrica: dos MS independientes que cooperan via REST para
     * entregar una respuesta agregada al cliente.
     *
     * Si ms-plantas esta caido, la respuesta llega igual pero el campo
     * "planta" contiene un objeto con la clave "error".
     */
    @GetMapping("/{id}/detalle")
    public ResponseEntity<Map<String, Object>> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerDetalleEnriquecido(id));
    }

    /** GET /api/v1/generadores/planta/{plantaId} - lista generadores de una planta. */
    @GetMapping("/planta/{plantaId}")
    public ResponseEntity<List<Generador>> porPlanta(@PathVariable Long plantaId) {
        return ResponseEntity.ok(service.buscarPorPlanta(plantaId));
    }

    /**
     * POST /api/v1/generadores - crea un nuevo generador.
     *
     * @Valid dispara las validaciones declaradas en GeneradorDto. Si fallan,
     * Spring lanza MethodArgumentNotValidException y el GlobalExceptionHandler
     * la traduce a 400 Bad Request con el detalle de cada campo.
     *
     * @RequestBody indica que el JSON del body se deserializa a GeneradorDto.
     *
     * Devolvemos 201 Created (no 200) por convencion REST: cuando se crea
     * un recurso, se usa 201.
     *
     * Internamente, el Service:
     *  1. Verifica que el codigo sea unico (si no, 422).
     *  2. Llama via WebClient a ms-plantas para verificar que la
     *     plantaId existe (si no, 422).
     */
    @PostMapping
    public ResponseEntity<Generador> crear(@Valid @RequestBody GeneradorDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    /** PUT /api/v1/generadores/{id} - actualiza el generador completo. */
    @PutMapping("/{id}")
    public ResponseEntity<Generador> actualizar(@PathVariable Long id, @Valid @RequestBody GeneradorDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * PATCH /api/v1/generadores/{id}/estado - cambia solo el estado.
     *
     * @RequestParam captura el query parameter "estado" de la URL,
     * por ejemplo: PATCH /api/v1/generadores/3/estado?estado=EN_MANTENCION
     *
     * PATCH se usa para cambios parciales: en lugar de mandar todo el
     * objeto via PUT, solo se modifica un campo puntual.
     */
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Generador> cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        return ResponseEntity.ok(service.cambiarEstado(id, estado));
    }

    /**
     * DELETE /api/v1/generadores/{id} - elimina un generador.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
