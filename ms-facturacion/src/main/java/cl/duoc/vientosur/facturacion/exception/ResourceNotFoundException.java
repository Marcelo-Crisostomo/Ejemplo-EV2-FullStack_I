package cl.duoc.vientosur.facturacion.exception;

/**
 * Excepcion de dominio "RECURSO NO ENCONTRADO".
 *
 * Se lanza cuando se busca por id una factura (u otro recurso) que no
 * existe en el repositorio. El GlobalExceptionHandler la captura y la
 * traduce a HTTP 404 Not Found.
 *
 * EXTIENDE RuntimeException:
 *  - No es checked, por lo que no obliga a declarar throws en cada metodo.
 *  - El flujo se aborta limpiamente y sube hasta el ControllerAdvice.
 *
 * USO TIPICO:
 *      repository.findById(id)
 *          .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada id=" + id));
 */
public class ResourceNotFoundException extends RuntimeException { public ResourceNotFoundException(String m) { super(m); } }
