package cl.duoc.vientosur.telemetria.controller;

import cl.duoc.vientosur.telemetria.dto.LecturaDto;
import cl.duoc.vientosur.telemetria.model.Lectura;
import cl.duoc.vientosur.telemetria.service.TelemetriaService;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * CONTROLLER - TelemetriaController
 *
 * Capa de PRESENTACION HTTP del MS. Su unica responsabilidad es:
 * recibir requests HTTP -> delegar al Service -> armar ResponseEntity.
 *
 * REGLA DE ORO:
 *  - El Controller NO contiene logica de negocio. NO accede al repository
 *    directamente. NO toma decisiones de dominio.
 *  - Si necesitas un IF complejo aqui, probablemente debe estar en el Service.
 *
 * MAPEO DE METODOS HTTP:
 *  - GET    /api/v1/telemetria                                -> listar
 *  - GET    /api/v1/telemetria/{id}                           -> obtener por id
 *  - GET    /api/v1/telemetria/generador/{generadorId}        -> filtrar por generador
 *  - GET    /api/v1/telemetria/generador/{id}/continuidad     -> R1 (regla principal)
 *  - POST   /api/v1/telemetria                                -> registrar lectura
 *  - DELETE /api/v1/telemetria/{id}                           -> eliminar
 *
 * @RestController = @Controller + @ResponseBody. Todos los metodos
 * devuelven JSON automaticamente, no vistas HTML.
 *
 * @RequestMapping("/api/v1/telemetria") fija el prefijo comun. La "v1"
 * permite versionar la API y evolucionarla sin romper a clientes antiguos.
 */
@RestController
@RequestMapping("/api/v1/telemetria")
public class TelemetriaController {

    private final TelemetriaService service;

    // Inyeccion por constructor (preferida sobre @Autowired en campo).
    public TelemetriaController(TelemetriaService service) { this.service = service; }

    /** GET /api/v1/telemetria - lista todas las lecturas. */
    @GetMapping
    public ResponseEntity<List<Lectura>> listar() { return ResponseEntity.ok(service.listar()); }

    /**
     * GET /api/v1/telemetria/{id} - obtiene una lectura puntual.
     * @PathVariable extrae el id desde la URL. Si no existe, el Service
     * lanza ResourceNotFoundException -> 404 via GlobalExceptionHandler.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Lectura> obtener(@PathVariable Long id) { return ResponseEntity.ok(service.obtener(id)); }

    /** GET /api/v1/telemetria/generador/{generadorId} - filtra por generador. */
    @GetMapping("/generador/{generadorId}")
    public ResponseEntity<List<Lectura>> porGenerador(@PathVariable Long generadorId) {
        return ResponseEntity.ok(service.listarPorGenerador(generadorId));
    }

    /**
     * POST /api/v1/telemetria - registra una nueva lectura.
     *
     * @Valid dispara las validaciones de LecturaDto. Si fallan -> 400.
     * @RequestBody indica que el JSON del body se mapea a LecturaDto.
     *
     * Devolvemos 201 Created (no 200) por convencion REST: cuando se
     * crea un recurso nuevo, el codigo correcto es 201.
     */
    @PostMapping
    public ResponseEntity<Lectura> registrar(@Valid @RequestBody LecturaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
    }

    /**
     * DELETE /api/v1/telemetria/{id} - elimina una lectura.
     * Convencion REST: DELETE exitoso devuelve 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/v1/telemetria/generador/{generadorId}/continuidad
     *
     * ENDPOINT QUE EXPONE LA REGLA R1.
     * Recibe el rango desde/hasta y delega al Service.verificarContinuidad,
     * que recorrera el rango en bloques de 15 minutos. Si encuentra bloques
     * vacios:
     *  - Genera alerta DATOS_FALTANTES en ms-alertas.
     *  - Marca el generador como INCOMUNICACION en ms-generadores.
     *
     * @RequestParam: parametros vienen como query string en la URL,
     * por ejemplo: ?desde=2025-05-05T08:00:00&hasta=2025-05-05T10:00:00
     * @DateTimeFormat fija el patron del string entrante.
     */
    @GetMapping("/generador/{generadorId}/continuidad")
    public ResponseEntity<Map<String, Object>> continuidad(
            @PathVariable Long generadorId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime desde,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime hasta) {
        return ResponseEntity.ok(service.verificarContinuidad(generadorId, desde, hasta));
    }
}
