package cl.duoc.vientosur.generadores.exception;

/**
 * EXCEPCION DE DOMINIO - ResourceNotFoundException
 *
 * Excepcion personalizada que indica que se intento acceder a un recurso
 * (en este MS, un Generador) que no existe.
 *
 * POR QUE EXTIENDE RuntimeException:
 *  - RuntimeException es "unchecked": no obliga a declararla en el throws
 *    de cada metodo. Esto mantiene las firmas limpias.
 *  - Para errores de logica/dominio (un id que no se encontro) se prefiere
 *    unchecked. Para errores de IO/red, se usan checked exceptions.
 *
 * COMO SE USA EN EL CODIGO:
 *      repository.findById(id)
 *          .orElseThrow(() -> new ResourceNotFoundException("..."));
 *
 * COMO SE TRADUCE A HTTP:
 *  - El GlobalExceptionHandler captura esta excepcion y devuelve un
 *    HTTP 404 Not Found con un cuerpo ApiError descriptivo.
 *  - Asi el Service puede simplemente lanzar la excepcion sin saber
 *    nada de codigos HTTP, manteniendo separadas las responsabilidades.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
