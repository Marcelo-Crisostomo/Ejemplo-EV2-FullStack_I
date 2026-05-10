package cl.duoc.vientosur.reportes.exception;

/**
 * EXCEPCION DE DOMINIO - ResourceNotFoundException
 *
 * Se lanza cuando se busca un recurso (un reporte) por id y no existe.
 * Es una RuntimeException (no checked) para no obligar al codigo a usar
 * try/catch en cada llamada: simplemente fluye hasta el GlobalExceptionHandler,
 * que la convierte en una respuesta HTTP 404 Not Found.
 *
 * EJEMPLO DE USO (en ReporteService):
 *      repository.findById(id)
 *          .orElseThrow(() -> new ResourceNotFoundException("Reporte no encontrado id=" + id));
 */
public class ResourceNotFoundException extends RuntimeException { public ResourceNotFoundException(String m) { super(m); } }
