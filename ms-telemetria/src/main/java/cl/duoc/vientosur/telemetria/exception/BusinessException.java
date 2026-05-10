package cl.duoc.vientosur.telemetria.exception;

/**
 * Excepcion de dominio que indica "el formato es valido pero la operacion
 * viola una regla de negocio".
 *
 * Se lanza desde el Service cuando se detecta una situacion del dominio
 * que impide completar la operacion (por ejemplo, registrar una lectura
 * para un generador inexistente). El GlobalExceptionHandler la traduce
 * a HTTP 422 Unprocessable Entity.
 *
 * DIFERENCIA ENTRE 400 Y 422:
 *  - 400 Bad Request: el JSON o los campos estan mal formados (sintaxis).
 *  - 422 Unprocessable Entity: el JSON esta bien, pero la operacion
 *    rompe una regla de negocio (semantica).
 *
 * EXTIENDE RuntimeException por las mismas razones que ResourceNotFoundException.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String m) { super(m); }
}
