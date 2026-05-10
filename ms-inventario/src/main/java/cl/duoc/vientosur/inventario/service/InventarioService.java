package cl.duoc.vientosur.inventario.service;

import cl.duoc.vientosur.inventario.dto.ComponenteDto;
import cl.duoc.vientosur.inventario.exception.BusinessException;
import cl.duoc.vientosur.inventario.exception.ResourceNotFoundException;
import cl.duoc.vientosur.inventario.model.Componente;
import cl.duoc.vientosur.inventario.model.SolicitudCompra;
import cl.duoc.vientosur.inventario.repository.ComponenteRepository;
import cl.duoc.vientosur.inventario.repository.SolicitudCompraRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - InventarioService
 *
 * Capa de LOGICA DE NEGOCIO. Orquesta los DOS repositorios del MS
 * (componentes y solicitudes de compra) para implementar todas las
 * operaciones de inventario.
 *
 * POR QUE ORQUESTA DOS REPOSITORIES:
 *  - Componente y SolicitudCompra son agregados distintos pero relacionados.
 *  - El Service es el lugar correcto para coordinar esa relacion: cuando
 *    el stock del componente llega a 0 al reservar, este service usa el
 *    SolicitudCompraRepository para CREAR automaticamente la solicitud
 *    de reabastecimiento.
 *  - Si esa coordinacion estuviera en el Controller, perderiamos cohesion
 *    (el Controller deberia conocer la regla de negocio) y mezclariamos
 *    capas. Si estuviera en el Repository, este sabria de otros agregados
 *    y violaria su responsabilidad unica.
 *
 * REGLA DE NEGOCIO PRINCIPAL: R3
 *  - "Antes de una mantencion correctiva debe haber repuesto disponible".
 *  - Implementada en verificarYReservarStock(): si hay stock se descuenta;
 *    si no, se genera SolicitudCompra automaticamente.
 *
 * INYECCION POR CONSTRUCTOR:
 *  - Spring inyecta automaticamente los dos repositorios por constructor.
 *  - Permite declararlos final (inmutables) y facilita los tests.
 */
@Service
public class InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioService.class);

    // Repositorio de componentes (catalogo).
    private final ComponenteRepository componenteRepo;
    // Repositorio de solicitudes de compra (eventos transaccionales).
    private final SolicitudCompraRepository solicitudRepo;

    public InventarioService(ComponenteRepository c, SolicitudCompraRepository s) {
        this.componenteRepo = c; this.solicitudRepo = s;
    }

    /** Lista todos los componentes. */
    public List<Componente> listar() { return componenteRepo.findAll(); }

    /** Obtiene un componente por id. Si no existe, lanza 404. */
    public Componente obtener(Long id) {
        return componenteRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Componente no encontrado id=" + id));
    }

    /** Obtiene un componente por su codigo (SKU). Util para POST /reservar. */
    public Componente obtenerPorCodigo(String codigo) {
        return componenteRepo.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Componente no encontrado codigo=" + codigo));
    }

    /**
     * Crea un nuevo componente.
     *
     * REGLA DE NEGOCIO: el codigo (SKU) debe ser unico. Si ya existe,
     * lanzamos BusinessException -> HTTP 422.
     */
    public Componente crear(ComponenteDto dto) {
        log.info("Creando componente codigo={} planta={}", dto.getCodigo(), dto.getPlantaId());
        if (componenteRepo.findByCodigo(dto.getCodigo()).isPresent()) {
            throw new BusinessException("Ya existe componente con codigo " + dto.getCodigo());
        }
        // Mapeo manual DTO -> Modelo. En proyectos grandes se usa MapStruct.
        Componente c = new Componente(null, dto.getCodigo(), dto.getDescripcion(),
                dto.getPlantaId(), dto.getStock(), dto.getStockMinimo(),
                dto.getProveedor(), dto.getPrecioCLP());
        return componenteRepo.save(c);
    }

    /**
     * Actualiza un componente existente.
     * Verifica que existe (obtener lanza 404 si no), sobrescribe los campos
     * y guarda.
     */
    public Componente actualizar(Long id, ComponenteDto dto) {
        Componente c = obtener(id);
        c.setCodigo(dto.getCodigo());
        c.setDescripcion(dto.getDescripcion());
        c.setPlantaId(dto.getPlantaId());
        c.setStock(dto.getStock());
        c.setStockMinimo(dto.getStockMinimo());
        c.setProveedor(dto.getProveedor());
        c.setPrecioCLP(dto.getPrecioCLP());
        return componenteRepo.save(c);
    }

    /** Elimina un componente. Si no existe, lanza 404. */
    public void eliminar(Long id) {
        if (!componenteRepo.existsById(id)) throw new ResourceNotFoundException("Componente no encontrado id=" + id);
        componenteRepo.deleteById(id);
    }

    /** Filtra componentes por planta. */
    public List<Componente> porPlanta(Long plantaId) { return componenteRepo.findByPlantaId(plantaId); }

    /**
     * REGLA R3 - VERIFICAR Y RESERVAR STOCK
     *
     * Es la operacion mas importante del MS y es lo que ms-mantencion
     * llama via HTTP antes de autorizar una mantencion correctiva.
     *
     * FLUJO COMPLETO (3 escenarios):
     *
     *  ESCENARIO 1 - STOCK = 0:
     *    No hay nada que reservar. Generamos automaticamente una
     *    SolicitudCompra al proveedor del componente, pidiendo al menos
     *    el stockMinimo (o la cantidad requerida si es mayor) y dejandola
     *    en estado "PENDIENTE_PROVEEDOR".
     *    Devolvemos disponible:false, estado:BLOQUEADO_POR_STOCK y el id
     *    de la solicitud generada.
     *    -> ms-mantencion sabe que NO puede ejecutar la mantencion y que
     *       hay un proceso de compra ya en marcha.
     *
     *  ESCENARIO 2 - STOCK > 0 PERO INSUFICIENTE:
     *    Hay algo, pero no alcanza para cubrir lo requerido. NO descontamos
     *    (es todo o nada) y NO generamos solicitud automatica (queda a
     *    decision humana decidir si parchar con stock parcial).
     *    Devolvemos disponible:false, estado:STOCK_INSUFICIENTE.
     *
     *  ESCENARIO 3 - STOCK SUFICIENTE:
     *    Descontamos del stock las unidades requeridas, guardamos el
     *    componente actualizado y devolvemos disponible:true,
     *    estado:RESERVADO con el stockRestante.
     *    -> ms-mantencion procede con la mantencion.
     *
     * POR QUE GENERAR LA SOLICITUD DE COMPRA AQUI Y NO EN OTRO MS:
     *  - Es una decision puramente del dominio inventario: cuando un
     *    componente cae a 0, hay que reabastecerlo. No requiere coordinar
     *    con otros MS, asi que se mantiene encapsulado en este Service.
     *
     * ENTRADA: codigoComponente (SKU) y cantidadRequerida.
     * SALIDA: Map con la informacion necesaria para que ms-mantencion
     * tome la decision (componenteId, codigo, stockActual, requerido,
     * disponible, estado, y cuando aplique solicitudCompraId / stockRestante).
     */
    public Map<String, Object> verificarYReservarStock(String codigoComponente, Integer cantidadRequerida) {
        log.info("R3: verificando stock codigo={} requerido={}", codigoComponente, cantidadRequerida);
        // Buscamos el componente. Si no existe -> 404 desde obtenerPorCodigo.
        Componente c = obtenerPorCodigo(codigoComponente);

        // Construimos la respuesta base con la informacion comun a los 3 escenarios.
        Map<String, Object> resp = new HashMap<>();
        resp.put("componenteId", c.getId());
        resp.put("codigo", c.getCodigo());
        resp.put("stockActual", c.getStock());
        resp.put("requerido", cantidadRequerida);

        // ESCENARIO 1: stock=0 -> generar solicitud de compra automatica.
        if (c.getStock() <= 0) {
            log.warn("R3: stock=0 para {} - generando solicitud de compra automatica", c.getCodigo());
            // Pedimos lo MAS GRANDE entre lo requerido y el stockMinimo,
            // asi cubrimos la necesidad inmediata y dejamos colchon.
            SolicitudCompra sol = new SolicitudCompra(null, c.getId(),
                    Math.max(cantidadRequerida, c.getStockMinimo()), c.getProveedor(),
                    LocalDateTime.now(), "PENDIENTE_PROVEEDOR");
            // Persistimos la solicitud en su propio repository.
            solicitudRepo.save(sol);
            resp.put("disponible", false);
            // Devolvemos el id para que ms-mantencion pueda mostrarlo o trackearlo.
            resp.put("solicitudCompraId", sol.getId());
            resp.put("estado", "BLOQUEADO_POR_STOCK");
            return resp;
        }

        // ESCENARIO 2: hay stock pero insuficiente. No reservamos parcialmente.
        if (c.getStock() < cantidadRequerida) {
            resp.put("disponible", false);
            resp.put("estado", "STOCK_INSUFICIENTE");
            log.warn("R3: stock {} insuficiente para requerimiento {}", c.getStock(), cantidadRequerida);
            return resp;
        }

        // ESCENARIO 3: hay stock suficiente -> reservar (descontar) y confirmar.
        c.setStock(c.getStock() - cantidadRequerida);
        componenteRepo.save(c);
        resp.put("disponible", true);
        resp.put("estado", "RESERVADO");
        resp.put("stockRestante", c.getStock());
        log.info("R3: reservadas {} unidades de {}, stock restante={}", cantidadRequerida, c.getCodigo(), c.getStock());
        return resp;
    }

    /**
     * Repone stock manualmente (cuando llega el repuesto desde el proveedor).
     * Suma la cantidad recibida al stock actual.
     */
    public Componente reponerStock(Long id, Integer cantidad) {
        Componente c = obtener(id);
        c.setStock(c.getStock() + cantidad);
        log.info("Stock repuesto componente id={} +{} unidades, total={}", id, cantidad, c.getStock());
        return componenteRepo.save(c);
    }

    /** Devuelve todo el historial de solicitudes de compra generadas. */
    public List<SolicitudCompra> listarSolicitudes() { return solicitudRepo.findAll(); }
}
