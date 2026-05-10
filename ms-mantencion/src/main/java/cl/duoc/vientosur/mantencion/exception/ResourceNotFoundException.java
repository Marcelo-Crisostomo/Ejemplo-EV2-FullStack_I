package cl.duoc.vientosur.mantencion.exception;

/**
 * EXCEPCION DE DOMINIO - ResourceNotFoundException
 *
 * Se lanza desde el Service cuando se solicita un recurso (una orden
 * de mantencion) que no existe. Por ejemplo:
 *   service.obtener(999L) -> findById(999) devuelve Optional vacio ->
 *   se lanza ResourceNotFoundException -> GlobalExceptionHandler
 *   responde HTTP 404 Not Found al cliente.
 *
 * EXTIENDE RuntimeException (unchecked) porque:
 *  - No queremos obligar a cada metodo a declarar "throws ...".
 *  - El manejo es centralizado en GlobalExceptionHandler.
 *  - El flujo se aborta automaticamente y se traduce a HTTP.
 *
 * SEMANTICA HTTP:
 *  - Esta excepcion siempre se mapea a 404 Not Found.
 *  - Es responsabilidad del cliente revisar si el id existe antes de
 *    consultarlo (o asumir que puede no existir).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String m) { super(m); }
}
