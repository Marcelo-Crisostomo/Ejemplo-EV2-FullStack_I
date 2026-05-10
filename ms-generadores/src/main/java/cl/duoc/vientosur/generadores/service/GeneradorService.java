package cl.duoc.vientosur.generadores.service;

import cl.duoc.vientosur.generadores.client.PlantasClient;
import cl.duoc.vientosur.generadores.dto.GeneradorDto;
import cl.duoc.vientosur.generadores.exception.BusinessException;
import cl.duoc.vientosur.generadores.exception.ResourceNotFoundException;
import cl.duoc.vientosur.generadores.model.Generador;
import cl.duoc.vientosur.generadores.repository.GeneradorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - GeneradorService
 *
 * Pertenece a la capa SERVICE del patron CSR. Su responsabilidad es la
 * LOGICA DE NEGOCIO: aplicar reglas, validaciones de dominio, coordinar
 * llamadas al repositorio y a otros servicios (en este caso, a otros
 * microservicios via WebClient).
 *
 * REGLA DE ORO:
 *  - El Service NO sabe nada de HTTP (no recibe Request, no devuelve
 *    ResponseEntity). Recibe DTOs/objetos del dominio y devuelve objetos
 *    del dominio. Las excepciones que lanza son del dominio
 *    (ResourceNotFoundException, BusinessException).
 *  - Asi, si en el futuro cambiamos el controlador de REST a GraphQL o
 *    a un consumer de RabbitMQ, el Service no se toca.
 *
 * INYECCION POR CONSTRUCTOR:
 *  - Spring detecta que la clase tiene un constructor con parametros e
 *    inyecta automaticamente los beans GeneradorRepository y PlantasClient.
 *  - Es preferible al @Autowired sobre el campo porque:
 *      1. Permite declarar las dependencias como final (inmutables).
 *      2. Facilita los tests unitarios (puedes pasar mocks por
 *         constructor sin necesidad de Spring).
 *
 * COMUNICACION ENTRE MICROSERVICIOS (PlantasClient):
 *  - Este Service NO accede directamente a la BD de ms-plantas (eso
 *    rompe la independencia de microservicios).
 *  - En su lugar, usa PlantasClient, que internamente llama via HTTP
 *    al ms-plantas (puerto 8081) usando WebClient.
 *  - Asi cada MS sigue siendo "duenio" de sus propios datos.
 */
@Service
public class GeneradorService {

    private static final Logger log = LoggerFactory.getLogger(GeneradorService.class);

    private final GeneradorRepository repository;
    private final PlantasClient plantasClient;

    // Inyeccion por constructor (recomendado por Spring desde 4.3+).
    // Spring detecta los parametros y resuelve los beans correspondientes.
    public GeneradorService(GeneradorRepository repository, PlantasClient plantasClient) {
        this.repository = repository;
        this.plantasClient = plantasClient;
    }

    /** Devuelve todos los generadores. Operacion simple, sin reglas. */
    public List<Generador> listar() { return repository.findAll(); }

    /**
     * Busca un generador por id. Si no existe, lanza ResourceNotFoundException
     * que el GlobalExceptionHandler traducira a HTTP 404.
     *
     * Nota: orElseThrow es la forma idiomatica de manejar Optional cuando
     * la ausencia del valor es un error.
     */
    public Generador obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Generador no encontrado id=" + id));
    }

    /**
     * Crea un nuevo generador a partir del DTO validado.
     *
     * REGLAS DE NEGOCIO QUE SE APLICAN AQUI:
     *  1. UNICIDAD DEL CODIGO: dos generadores no pueden compartir codigo
     *     (ej. AEG-001). Si ya existe, se lanza BusinessException -> HTTP 422.
     *
     *  2. INTEGRIDAD INTER-MICROSERVICIO: como el generador apunta a una
     *     planta del ms-plantas, antes de aceptarlo se le pregunta a
     *     ms-plantas via WebClient si esa planta existe. Si no existe o
     *     ms-plantas no responde, se lanza BusinessException -> HTTP 422.
     *
     *     Este es el flujo clave de comunicacion entre MS:
     *        ms-generadores  --HTTP GET-->  ms-plantas /api/v1/plantas/{id}
     *        ms-plantas      --200/404-->  ms-generadores
     *
     *     Si el otro MS esta caido, NO podemos crear el generador sin
     *     correr el riesgo de tener un dato huerfano. Por eso se rechaza.
     *
     *  3. ESTADO POR DEFECTO: si el cliente no manda estado, se asume
     *     "OPERATIVO" (el caso normal al instalar un equipo nuevo).
     */
    public Generador crear(GeneradorDto dto) {
        log.info("Creando generador codigo={} planta={}", dto.getCodigo(), dto.getPlantaId());

        // Validacion de unicidad por codigo.
        boolean codigoDuplicado = repository.findAll().stream()
                .anyMatch(g -> g.getCodigo().equalsIgnoreCase(dto.getCodigo()));
        if (codigoDuplicado) throw new BusinessException("Ya existe un generador con codigo: " + dto.getCodigo());

        // Llamada inter-microservicio para verificar la existencia de la planta.
        // El cliente devuelve un Map. Si trae la clave "error", significa que
        // ms-plantas respondio 404 o que hubo un fallo de red/timeout.
        Map<String, Object> planta = plantasClient.obtenerPlanta(dto.getPlantaId());
        if (planta == null || planta.containsKey("error")) {
            throw new BusinessException("Planta id=" + dto.getPlantaId() + " no existe o ms-plantas no responde");
        }

        // Mapeo manual DTO -> Modelo. En proyectos grandes se usa MapStruct
        // o ModelMapper, pero aqui es trivial y mas explicito hacerlo a mano.
        Generador g = new Generador(null, dto.getCodigo(), dto.getPlantaId(), dto.getTipo(),
                dto.getModelo(), dto.getCapacidadMw(),
                dto.getEstado() != null ? dto.getEstado() : "OPERATIVO",
                dto.getFechaInstalacion());
        return repository.save(g);
    }

    /**
     * Actualiza un generador existente.
     * Primero verifica que existe (obtener lanza 404 si no), luego
     * sobrescribe los campos y guarda.
     *
     * Nota: en una implementacion mas estricta, tambien deberiamos
     * revalidar la planta nueva si el cliente cambia plantaId. Por
     * simplicidad academica aqui no se hace, pero es buen ejercicio
     * pensar como agregarlo.
     */
    public Generador actualizar(Long id, GeneradorDto dto) {
        Generador g = obtener(id);
        g.setCodigo(dto.getCodigo());
        g.setPlantaId(dto.getPlantaId());
        g.setTipo(dto.getTipo());
        g.setModelo(dto.getModelo());
        g.setCapacidadMw(dto.getCapacidadMw());
        // Estos dos campos solo se actualizan si vienen en el DTO (PUT parcial).
        if (dto.getEstado() != null) g.setEstado(dto.getEstado());
        if (dto.getFechaInstalacion() != null) g.setFechaInstalacion(dto.getFechaInstalacion());
        log.info("Generador id={} actualizado", id);
        return repository.save(g);
    }

    /**
     * Elimina un generador. Si no existe, lanza 404.
     * Importante validar antes de borrar: si simplemente llamamos
     * deleteById sobre un id inexistente, no falla pero no es seguro
     * para el cliente (perderia el feedback).
     */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Generador no encontrado id=" + id);
        repository.deleteById(id);
        log.info("Generador id={} eliminado", id);
    }

    /**
     * Cambia solo el estado de un generador (operacion PATCH).
     * Util para flujos de operacion como "poner en mantencion" sin
     * tener que enviar el objeto completo.
     */
    public Generador cambiarEstado(Long id, String nuevoEstado) {
        Generador g = obtener(id);
        log.info("Cambio de estado generador id={} de {} a {}", id, g.getEstado(), nuevoEstado);
        g.setEstado(nuevoEstado);
        return repository.save(g);
    }

    /**
     * Endpoint enriquecido: combina datos del generador con info de la
     * planta a la que pertenece, traidos via WebClient desde ms-plantas.
     *
     * FLUJO:
     *  1. Buscamos el generador localmente (obtener -> 404 si no existe).
     *  2. Llamamos a ms-plantas via PlantasClient para traer la planta
     *     completa (region, comuna, capacidad, etc.).
     *  3. Devolvemos un Map con ambas piezas: { "generador": ..., "planta": ... }.
     *
     * POR QUE ENRIQUECER EN BACKEND:
     *  - Evita que el frontend tenga que hacer 2 llamadas (una a generadores,
     *    otra a plantas) y armar el objeto manualmente.
     *  - Centraliza la logica de "si ms-plantas no responde, devuelve un
     *    error coherente en lugar de romper el frontend".
     *
     * POR QUE Map<String, Object> EN LUGAR DE UN DTO TIPADO:
     *  - Es flexible y rapido de implementar para fines academicos.
     *  - En produccion, conviene crear un GeneradorDetalleDto con los
     *    campos exactos para tener un contrato claro y autocompletado.
     */
    public Map<String, Object> obtenerDetalleEnriquecido(Long id) {
        Generador g = obtener(id);
        Map<String, Object> resp = new HashMap<>();
        resp.put("generador", g);
        // Llamada HTTP a ms-plantas. Si falla, plantasClient devuelve un Map
        // con la clave "error", de modo que la respuesta nunca se rompe.
        resp.put("planta", plantasClient.obtenerPlanta(g.getPlantaId()));
        return resp;
    }

    /** Filtro por plantaId. Util para frontend o reportes por planta. */
    public List<Generador> buscarPorPlanta(Long plantaId) {
        return repository.findByPlantaId(plantaId);
    }
}
