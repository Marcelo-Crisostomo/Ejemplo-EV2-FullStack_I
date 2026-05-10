package cl.duoc.vientosur.alertas.service;

import cl.duoc.vientosur.alertas.dto.AlertaDto;
import cl.duoc.vientosur.alertas.exception.BusinessException;
import cl.duoc.vientosur.alertas.exception.ResourceNotFoundException;
import cl.duoc.vientosur.alertas.model.Alerta;
import cl.duoc.vientosur.alertas.repository.AlertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * SERVICE - AlertaService
 *
 * Capa SERVICE del patron CSR. Concentra la LOGICA DE NEGOCIO del dominio
 * "Alerta": creacion, actualizacion, cierre y consultas filtradas.
 *
 * REGLA DE ORO:
 *  - El Service NO sabe nada de HTTP. Recibe DTOs y devuelve modelos del
 *    dominio. Si una regla se rompe, lanza excepciones del dominio
 *    (ResourceNotFoundException, BusinessException) que el handler global
 *    traduce a codigos HTTP.
 *
 * REGLAS DE NEGOCIO IMPLEMENTADAS:
 *  - Toda alerta nueva nace en estado "ABIERTA".
 *  - Una alerta CERRADA no puede volver a cerrarse (idempotencia /
 *    proteccion contra doble click).
 *  - Al cerrar, se registra fechaCierre = ahora para trazabilidad.
 *
 * INYECCION POR CONSTRUCTOR: declaramos el repository como final para
 * inmutabilidad y para facilitar tests con mocks.
 */
@Service
public class AlertaService {

    private static final Logger log = LoggerFactory.getLogger(AlertaService.class);

    private final AlertaRepository repository;

    public AlertaService(AlertaRepository repository) { this.repository = repository; }

    /** Lista todas las alertas. Operacion simple, sin reglas. */
    public List<Alerta> listar() { return repository.findAll(); }

    /**
     * Busca por id. Si no existe, lanza 404 a traves del handler global.
     * Patron Optional.orElseThrow es la forma idiomatica de manejar el
     * caso "no encontrado" como excepcion.
     */
    public Alerta obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada id=" + id));
    }

    /** Devuelve todas las alertas asociadas a un generador especifico. */
    public List<Alerta> porGenerador(Long g) { return repository.findByGeneradorId(g); }

    /** Devuelve todas las alertas en un estado dado (ABIERTA / CERRADA). */
    public List<Alerta> porEstado(String e) { return repository.findByEstado(e); }

    /**
     * Crea una nueva alerta a partir del DTO validado.
     *
     * REGLAS DE NEGOCIO APLICADAS AQUI:
     *  - Estado inicial siempre "ABIERTA": el Service obliga el invariante,
     *    NO confia en lo que mande el cliente.
     *  - fechaCreacion = ahora: marca el momento exacto del incidente.
     *  - fechaCierre = null: la alerta acaba de nacer, aun no se cerro.
     *
     * Quien llama tipicamente a este metodo:
     *  - ms-telemetria (cuando detecta DATOS_FALTANTES).
     *  - Operadores via Postman/Frontend.
     */
    public Alerta crear(AlertaDto dto) {
        log.info("Generando alerta tipo={} severidad={} generador={}", dto.getTipo(), dto.getSeveridad(), dto.getGeneradorId());
        Alerta a = new Alerta(null, dto.getGeneradorId(), dto.getTipo(), dto.getDescripcion(),
                dto.getSeveridad(), "ABIERTA", LocalDateTime.now(), null);
        return repository.save(a);
    }

    /**
     * Cierra una alerta abierta.
     *
     * REGLA DE NEGOCIO: una alerta ya CERRADA no puede cerrarse de nuevo.
     * Esto protege la trazabilidad (fechaCierre no se sobrescribe) y evita
     * efectos secundarios al hacer doble click en la UI.
     *
     * Si se intenta, se lanza BusinessException -> HTTP 422.
     */
    public Alerta cerrar(Long id) {
        Alerta a = obtener(id);
        if ("CERRADA".equals(a.getEstado())) {
            // 422 = la peticion es valida pero viola una regla del dominio.
            throw new BusinessException("La alerta " + id + " ya esta cerrada");
        }
        a.setEstado("CERRADA");
        a.setFechaCierre(LocalDateTime.now());
        log.info("Alerta id={} cerrada", id);
        return repository.save(a);
    }

    /**
     * Actualiza datos editables de una alerta (tipo, descripcion, severidad).
     * No permite cambiar estado ni fechas: para eso existe el metodo cerrar().
     */
    public Alerta actualizar(Long id, AlertaDto dto) {
        Alerta a = obtener(id);
        a.setTipo(dto.getTipo());
        a.setDescripcion(dto.getDescripcion());
        a.setSeveridad(dto.getSeveridad());
        return repository.save(a);
    }

    /**
     * Elimina una alerta. Validamos primero que existe para devolver 404
     * coherente al cliente (deleteById de un id inexistente no falla solo,
     * pero el cliente no recibiria feedback).
     */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Alerta no encontrada id=" + id);
        repository.deleteById(id);
    }
}
