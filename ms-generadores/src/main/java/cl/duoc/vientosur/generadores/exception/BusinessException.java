package cl.duoc.vientosur.generadores.exception;

/**
 * EXCEPCION DE DOMINIO - BusinessException
 *
 * Excepcion personalizada que indica que una REGLA DE NEGOCIO fue violada.
 *
 * EJEMPLOS EN ESTE MS:
 *  - El codigo de generador ya existe (duplicado).
 *  - La planta a la que se asocia el generador no existe en ms-plantas.
 *  - El ms-plantas no responde y por lo tanto no podemos verificar
 *    integridad referencial.
 *
 * POR QUE EXTIENDE RuntimeException:
 *  - Igual que ResourceNotFoundException: unchecked, mas comoda de usar.
 *
 * COMO SE TRADUCE A HTTP:
 *  - El GlobalExceptionHandler la captura y devuelve HTTP 422
 *    Unprocessable Entity. Es el codigo correcto cuando el request esta
 *    bien formado pero no se puede procesar por una regla del dominio.
 *
 * DIFERENCIA 400 vs 422:
 *  - 400 = el JSON viene mal formado o hay un campo invalido (validacion).
 *  - 422 = el JSON esta bien, pero algo del negocio impide ejecutarlo.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
