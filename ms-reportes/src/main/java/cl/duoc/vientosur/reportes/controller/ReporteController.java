package cl.duoc.vientosur.reportes.controller;

import cl.duoc.vientosur.reportes.dto.ReporteRequestDto;
import cl.duoc.vientosur.reportes.model.Reporte;
import cl.duoc.vientosur.reportes.service.ReporteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER - ReporteController
 *
 * Capa CONTROLLER del patron CSR (Controller-Service-Repository) en el
 * MS de consolidacion. Recibe peticiones HTTP, delega al ReporteService
 * y arma la respuesta. NO tiene logica de negocio.
 *
 * ENDPOINTS EXPUESTOS:
 *  - GET    /api/v1/reportes        -> lista reportes ya generados.       200
 *  - GET    /api/v1/reportes/{id}   -> detalle de un reporte.             200 | 404
 *  - POST   /api/v1/reportes        -> dispara la consolidacion (la magia
 *                                       que llama a los 3 MS).            201 | 400
 *  - DELETE /api/v1/reportes/{id}   -> borra el reporte consolidado.      204 | 404
 *
 * EL POST ES EL ENDPOINT MAS POTENTE PARA LA DEFENSA:
 *  Cuando se invoca POST /api/v1/reportes, el ReporteService dispara TRES
 *  llamadas WebClient (a telemetria, inyeccion y contratos) y entrega un
 *  reporte consolidado. Es la demostracion mas clara del valor de los
 *  microservicios.
 *
 * @RestController = @Controller + @ResponseBody (todo retorno se serializa
 * automaticamente a JSON).
 *
 * @RequestMapping("/api/v1/reportes") = prefijo comun a todas las rutas.
 * El "v1" deja espacio para evolucionar el contrato sin romper a clientes
 * antiguos cuando se publique una v2.
 *
 * SEGURIDAD:
 *  Todos los endpoints requieren autenticacion (HTTP Basic). Los GET
 *  necesitan estar autenticado y los demas requieren rol ADMIN. Esto se
 *  configura en SecurityConfig.
 */
@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {

    private final ReporteService service;
    // Inyeccion por constructor del Service. Spring resuelve la dependencia.
    public ReporteController(ReporteService service) { this.service = service; }

    /** GET /api/v1/reportes - lista todos los reportes ya generados. */
    @GetMapping
    public ResponseEntity<List<Reporte>> listar() { return ResponseEntity.ok(service.listar()); }

    /**
     * GET /api/v1/reportes/{id} - obtiene un reporte puntual.
     * Si no existe, el Service lanza ResourceNotFoundException y el
     * GlobalExceptionHandler responde HTTP 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Reporte> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    /**
     * POST /api/v1/reportes - genera un nuevo reporte consolidado.
     *
     * @Valid dispara las validaciones declaradas en ReporteRequestDto
     * (tipo permitido, formato de periodo, plantaId positivo). Si fallan,
     * Spring lanza MethodArgumentNotValidException que el handler global
     * convierte en HTTP 400 con detalle por campo.
     *
     * Convencion REST: cuando se crea un recurso se devuelve 201 Created
     * (no 200 OK). El body lleva el reporte recien creado.
     *
     * NOTA: este es el endpoint que dispara las TRES llamadas WebClient
     * (ms-telemetria + ms-inyeccion + ms-contratos). Es el endpoint
     * mas representativo del valor del MS para la defensa.
     */
    @PostMapping
    public ResponseEntity<Reporte> generar(@Valid @RequestBody ReporteRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.generar(dto));
    }

    /**
     * DELETE /api/v1/reportes/{id} - borra un reporte consolidado.
     * Convencion REST: DELETE exitoso devuelve 204 No Content (sin body).
     * No afecta a los datos en los MS origen, solo al reporte local.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
