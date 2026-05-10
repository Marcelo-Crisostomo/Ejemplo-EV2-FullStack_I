package cl.duoc.vientosur.plantas.exception;

/**
 * Excepcion que se lanza cuando se intenta acceder a un recurso
 * (planta, generador, etc.) que NO EXISTE en el sistema.
 *
 * Ejemplos:
 *  - GET /api/v1/plantas/9999 cuando solo hay 3 plantas.
 *  - DELETE /api/v1/plantas/42 cuando ese id no existe.
 *
 * El GlobalExceptionHandler la captura y la traduce a HTTP 404 Not Found.
 *
 * Extiende RuntimeException para no obligar a declararla en cada metodo.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
