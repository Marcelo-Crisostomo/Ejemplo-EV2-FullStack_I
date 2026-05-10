package cl.duoc.vientosur.telemetria.exception;

/**
 * Excepcion de dominio que indica "el recurso solicitado no existe".
 *
 * Se lanza tipicamente desde el Service cuando un id pedido por el cliente
 * no esta en el repositorio. El GlobalExceptionHandler la captura y la
 * traduce a HTTP 404 Not Found.
 *
 * EXTIENDE RuntimeException (unchecked):
 *  - Asi no obliga a declarar "throws" en cada metodo que la lance.
 *  - Spring maneja excepciones unchecked sin problema y permite el rollback
 *    automatico de transacciones (si hubiera BD).
 *
 * USO:
 *      repository.findById(id)
 *          .orElseThrow(() -> new ResourceNotFoundException("Lectura no encontrada id=" + id));
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String m) { super(m); }
}
