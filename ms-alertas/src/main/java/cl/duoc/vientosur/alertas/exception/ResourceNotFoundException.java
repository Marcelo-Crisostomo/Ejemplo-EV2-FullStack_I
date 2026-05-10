package cl.duoc.vientosur.alertas.exception;

/**
 * Excepcion del dominio para senalizar que un recurso solicitado NO existe.
 *
 * USO:
 *  - El Service la lanza cuando, por ejemplo, se busca una alerta por id y
 *    el repositorio devuelve Optional.empty().
 *  - El GlobalExceptionHandler la captura y la traduce a HTTP 404 Not Found.
 *
 * POR QUE EXTIENDE RuntimeException:
 *  - Asi NO obliga a declararla con throws en cada metodo (no es una
 *    excepcion verificada). Esto es lo idiomatico en Spring para errores
 *    de dominio.
 *
 * VENTAJA DE TENER UNA EXCEPCION PROPIA (en vez de devolver null):
 *  - El flujo del codigo es mas claro: si llegas a la siguiente linea es
 *    porque encontraste el recurso.
 *  - Se evita el riesgo de NullPointerException.
 *  - Permite mapeo automatico al codigo HTTP correcto desde un solo lugar.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String m) { super(m); }
}
