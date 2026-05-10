package cl.duoc.vientosur.plantas.exception;

/**
 * Excepcion de DOMINIO - se lanza cuando se viola una REGLA DE NEGOCIO.
 *
 * Ejemplos de uso:
 *  - "Ya existe una planta con ese nombre" (unicidad).
 *  - "No se puede facturar mas MWh de los que el contrato permite" (R4).
 *  - "El tecnico no esta certificado para este tipo de planta" (R5).
 *
 * El GlobalExceptionHandler la captura y la transforma en HTTP 422
 * (Unprocessable Entity) - codigo correcto para "la peticion es valida
 * sintacticamente, pero viola una regla de negocio".
 *
 * NO confundir con:
 *  - ResourceNotFoundException -> 404 (recurso no existe).
 *  - MethodArgumentNotValidException -> 400 (formato/validacion invalida).
 *
 * Extiende RuntimeException (no Exception) para no obligar a declararla
 * en cada metodo (no es checked).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
