package cl.duoc.vientosur.tecnicos.exception;

/**
 * Excepcion del dominio para senalizar que un recurso solicitado NO existe.
 *
 * USO:
 *  - El TecnicoService la lanza cuando se busca un tecnico por id y el
 *    repositorio devuelve Optional.empty().
 *  - El GlobalExceptionHandler la captura y traduce a HTTP 404 Not Found.
 *
 * Extiende RuntimeException para no obligar a declararla con throws en
 * cada metodo (idiomatico en Spring para errores de dominio).
 */
public class ResourceNotFoundException extends RuntimeException { public ResourceNotFoundException(String m) { super(m); } }
