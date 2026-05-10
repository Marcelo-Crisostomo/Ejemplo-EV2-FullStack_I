package cl.duoc.vientosur.inyeccion.exception;

/**
 * EXCEPCION DE DOMINIO - BusinessException
 *
 * Se lanza cuando el request es sintacticamente correcto, pero viola una
 * REGLA DE NEGOCIO del dominio. Por ejemplo:
 *  - Registrar una inyeccion para un generador que no tiene telemetria (R1).
 *  - Reportar al CEN una inyeccion que ya estaba REPORTADO_CEN.
 *
 * COMO SE USA:
 *  - El Service la lanza:
 *      throw new BusinessException("R1: el generador X no tiene telemetria...");
 *  - El GlobalExceptionHandler la captura y devuelve HTTP 422 Unprocessable Entity.
 *
 * DIFERENCIA CON 400 BAD REQUEST:
 *  - 400 = el request esta MAL FORMADO (campo vacio, tipo erroneo). Lo
 *          arregla el cliente cambiando el JSON.
 *  - 422 = el request esta BIEN, pero la operacion no se puede completar
 *          por reglas del negocio (sin telemetria, ya reportada, etc.).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String m) { super(m); }
}
