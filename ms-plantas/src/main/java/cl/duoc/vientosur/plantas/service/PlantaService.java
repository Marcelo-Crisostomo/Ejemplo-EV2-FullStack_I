package cl.duoc.vientosur.plantas.service;

import cl.duoc.vientosur.plantas.dto.PlantaDto;
import cl.duoc.vientosur.plantas.exception.BusinessException;
import cl.duoc.vientosur.plantas.exception.ResourceNotFoundException;
import cl.duoc.vientosur.plantas.model.Planta;
import cl.duoc.vientosur.plantas.repository.PlantaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SERVICE - PlantaService
 *
 * Pertenece a la capa SERVICE del patron CSR. Su responsabilidad es la
 * LOGICA DE NEGOCIO: aplicar reglas, validaciones de dominio, coordinar
 * llamadas al repositorio y a otros servicios.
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
 *    inyecta automaticamente el bean PlantaRepository.
 *  - Es preferible al @Autowired sobre el campo porque:
 *      1. Permite declarar el repository como final (inmutable).
 *      2. Facilita los tests unitarios (puedes pasar un mock por
 *         constructor sin necesidad de Spring).
 *
 * LOGS SLF4J:
 *  - Usamos LoggerFactory.getLogger(...) en lugar de System.out.println
 *    porque permite niveles (INFO, WARN, ERROR), formato y enviar logs
 *    a archivos sin tocar el codigo.
 *  - log.info("...{}...", parametro) es mejor que concatenar con + porque
 *    SLF4J solo evalua los parametros si el nivel esta activo.
 */
@Service
public class PlantaService {

    private static final Logger log = LoggerFactory.getLogger(PlantaService.class);

    private final PlantaRepository repository;

    // Inyeccion por constructor (recomendado por Spring desde 4.3+).
    public PlantaService(PlantaRepository repository) {
        this.repository = repository;
    }

    /** Devuelve todas las plantas. Operacion simple, sin reglas. */
    public List<Planta> listar() {
        log.info("Listando todas las plantas");
        return repository.findAll();
    }

    /**
     * Busca una planta por id. Si no existe, lanza ResourceNotFoundException
     * que el GlobalExceptionHandler traducira a HTTP 404.
     *
     * Nota: orElseThrow es la forma idiomatica de manejar Optional cuando
     * la ausencia del valor es un error.
     */
    public Planta obtener(Long id) {
        log.info("Buscando planta con id={}", id);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Planta no encontrada con id=" + id));
    }

    /**
     * Crea una nueva planta a partir del DTO validado.
     *
     * REGLA DE NEGOCIO local: el nombre de la planta debe ser unico.
     * Si ya existe una con el mismo nombre, se lanza BusinessException
     * (HTTP 422). Esta logica vive aqui porque es una regla del dominio,
     * no del transporte HTTP.
     *
     * El estado se asume "OPERATIVA" si el cliente no lo especifica
     * (regla de negocio: las plantas nuevas se asumen operativas).
     */
    public Planta crear(PlantaDto dto) {
        log.info("Creando planta con nombre={} tipo={}", dto.getNombre(), dto.getTipoFuente());

        // Validacion de unicidad por nombre.
        boolean duplicada = repository.findAll().stream()
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(dto.getNombre()));
        if (duplicada) {
            // Lanzar la excepcion aborta el flujo. El GlobalExceptionHandler
            // la captura y devuelve 422 Unprocessable Entity al cliente.
            throw new BusinessException("Ya existe una planta con el nombre: " + dto.getNombre());
        }

        // Mapeo manual DTO -> Modelo. En proyectos grandes se usa MapStruct
        // o ModelMapper, pero aqui es trivial y mas explicito hacerlo a mano.
        Planta planta = new Planta(null, dto.getNombre(), dto.getTipoFuente(), dto.getRegion(),
                dto.getComuna(), dto.getLatitud(), dto.getLongitud(),
                dto.getCapacidadInstaladaMw(),
                dto.getEstado() != null ? dto.getEstado() : "OPERATIVA");

        Planta guardada = repository.save(planta);
        log.info("Planta creada con id={}", guardada.getId());
        return guardada;
    }

    /**
     * Actualiza una planta existente.
     * Primero verifica que existe (obtener lanza 404 si no), luego
     * sobrescribe los campos y guarda.
     */
    public Planta actualizar(Long id, PlantaDto dto) {
        log.info("Actualizando planta id={}", id);
        Planta existente = obtener(id);
        existente.setNombre(dto.getNombre());
        existente.setTipoFuente(dto.getTipoFuente());
        existente.setRegion(dto.getRegion());
        existente.setComuna(dto.getComuna());
        existente.setLatitud(dto.getLatitud());
        existente.setLongitud(dto.getLongitud());
        existente.setCapacidadInstaladaMw(dto.getCapacidadInstaladaMw());
        // El estado solo se actualiza si viene en el DTO (PUT parcial).
        if (dto.getEstado() != null) existente.setEstado(dto.getEstado());
        return repository.save(existente);
    }

    /**
     * Elimina una planta. Si no existe, lanza 404.
     * Importante validar antes de borrar: si simplemente llamamos
     * deleteById sobre un id inexistente, no falla pero no es seguro
     * para el cliente (perderia el feedback).
     */
    public void eliminar(Long id) {
        log.info("Eliminando planta id={}", id);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Planta no encontrada con id=" + id);
        }
        repository.deleteById(id);
    }

    /** Filtro por tipo de fuente. Util para frontend o reportes. */
    public List<Planta> buscarPorTipo(String tipo) {
        return repository.findByTipoFuente(tipo);
    }
}
