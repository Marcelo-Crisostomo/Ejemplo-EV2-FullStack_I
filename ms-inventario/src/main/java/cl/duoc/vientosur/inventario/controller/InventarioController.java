package cl.duoc.vientosur.inventario.controller;

import cl.duoc.vientosur.inventario.dto.ComponenteDto;
import cl.duoc.vientosur.inventario.model.Componente;
import cl.duoc.vientosur.inventario.model.SolicitudCompra;
import cl.duoc.vientosur.inventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * CONTROLLER - InventarioController
 *
 * Capa de PRESENTACION HTTP del MS. Solo recibe requests, delega al Service
 * y arma ResponseEntity con el codigo HTTP correcto.
 *
 * REGLA DE ORO:
 *  - El Controller NO contiene logica de negocio. NO accede al repository
 *    directamente. Su unica responsabilidad es traducir HTTP <-> Service.
 *
 * MAPEO DE METODOS HTTP:
 *  - GET    /api/v1/inventario                          -> listar componentes
 *  - GET    /api/v1/inventario/{id}                     -> obtener por id
 *  - GET    /api/v1/inventario/codigo/{codigo}          -> obtener por SKU
 *  - GET    /api/v1/inventario/planta/{plantaId}        -> componentes de una planta
 *  - POST   /api/v1/inventario                          -> crear componente
 *  - PUT    /api/v1/inventario/{id}                     -> actualizar componente
 *  - PATCH  /api/v1/inventario/{id}/reponer             -> sumar stock
 *  - DELETE /api/v1/inventario/{id}                     -> eliminar componente
 *  - POST   /api/v1/inventario/reservar                 -> R3 (regla principal)
 *  - GET    /api/v1/inventario/solicitudes-compra       -> historial de solicitudes
 *
 * @RestController = @Controller + @ResponseBody. Todos los metodos retornan
 * JSON automaticamente.
 *
 * @RequestMapping("/api/v1/inventario") fija el prefijo comun. La "v1"
 * permite versionar la API.
 */
@RestController
@RequestMapping("/api/v1/inventario")
public class InventarioController {

    private final InventarioService service;
    public InventarioController(InventarioService service) { this.service = service; }

    /** GET /api/v1/inventario - lista todos los componentes. */
    @GetMapping
    public ResponseEntity<List<Componente>> listar() { return ResponseEntity.ok(service.listar()); }

    /** GET /api/v1/inventario/{id} - obtiene un componente por id. 404 si no existe. */
    @GetMapping("/{id}")
    public ResponseEntity<Componente> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    /** GET /api/v1/inventario/codigo/{codigo} - busca por SKU (ej: ASPA-V90). */
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<Componente> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(service.obtenerPorCodigo(codigo));
    }

    /** GET /api/v1/inventario/planta/{plantaId} - filtra por planta. */
    @GetMapping("/planta/{plantaId}")
    public ResponseEntity<List<Componente>> porPlanta(@PathVariable Long plantaId) {
        return ResponseEntity.ok(service.porPlanta(plantaId));
    }

    /**
     * POST /api/v1/inventario - crea un nuevo componente.
     * @Valid dispara las validaciones de ComponenteDto. Si fallan -> 400.
     * Devuelve 201 Created por convencion REST.
     */
    @PostMapping
    public ResponseEntity<Componente> crear(@Valid @RequestBody ComponenteDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    /** PUT /api/v1/inventario/{id} - actualiza el componente completo. */
    @PutMapping("/{id}")
    public ResponseEntity<Componente> actualizar(@PathVariable Long id, @Valid @RequestBody ComponenteDto dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    /**
     * PATCH /api/v1/inventario/{id}/reponer?cantidad=X
     *
     * Suma la cantidad indicada al stock actual del componente. Es la
     * accion que se ejecuta cuando llega un repuesto del proveedor.
     *
     * Usamos PATCH (no PUT) porque modificamos solo UN campo (stock),
     * no el componente completo. Es la convencion REST para actualizaciones
     * parciales.
     */
    @PatchMapping("/{id}/reponer")
    public ResponseEntity<Componente> reponer(@PathVariable Long id, @RequestParam Integer cantidad) {
        return ResponseEntity.ok(service.reponerStock(id, cantidad));
    }

    /**
     * DELETE /api/v1/inventario/{id} - elimina el componente.
     * Convencion REST: DELETE exitoso -> 204 No Content (sin body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/v1/inventario/reservar?codigoComponente=X&cantidad=N
     *
     * ENDPOINT QUE EXPONE LA REGLA R3.
     * Es invocado por ms-mantencion antes de autorizar una mantencion
     * correctiva. Posibles respuestas:
     *  - { disponible:true, estado:RESERVADO, stockRestante:N }
     *      -> ms-mantencion procede con la mantencion.
     *  - { disponible:false, estado:BLOQUEADO_POR_STOCK, solicitudCompraId:X }
     *      -> stock=0; el sistema genero automaticamente la solicitud
     *         de compra. ms-mantencion debe esperar el repuesto.
     *  - { disponible:false, estado:STOCK_INSUFICIENTE }
     *      -> hay stock pero no alcanza la cantidad pedida.
     *
     * Devolvemos 200 OK siempre que la operacion sea SEMANTICAMENTE valida
     * (no es un error que no haya stock; el cliente espera esa respuesta).
     */
    @PostMapping("/reservar")
    public ResponseEntity<Map<String, Object>> reservar(
            @RequestParam String codigoComponente,
            @RequestParam Integer cantidad) {
        return ResponseEntity.ok(service.verificarYReservarStock(codigoComponente, cantidad));
    }

    /**
     * GET /api/v1/inventario/solicitudes-compra
     *
     * Devuelve el historial completo de solicitudes de compra generadas
     * automaticamente por el sistema (regla R3) o manualmente. Sirve para
     * que el equipo de operacion vea que repuestos hay en proceso de
     * compra.
     */
    @GetMapping("/solicitudes-compra")
    public ResponseEntity<List<SolicitudCompra>> solicitudes() {
        return ResponseEntity.ok(service.listarSolicitudes());
    }
}
