package cl.duoc.vientosur.contratos.exception;

/**
 * EXCEPCION DE DOMINIO - BusinessException
 *
 * Se lanza cuando el request es sintacticamente correcto, pero viola una
 * REGLA DE NEGOCIO del dominio. Por ejemplo:
 *  - Crear un contrato con numero duplicado.
 *  - Registrar un consumo que supera el saldo PPA (R4).
 *  - Registrar consumo en un contrato que no esta ACTIVO.
 *  - fechaFin anterior a fechaInicio.
 *
 * COMO SE USA:
 *  - El Service la lanza:
 *      throw new BusinessException("R4 violada: el consumo ... supera el saldo ...");
 *  - El GlobalExceptionHandler la captura y devuelve HTTP 422 Unprocessable Entity.
 *
 * DIFERENCIA CON 400 BAD REQUEST:
 *  - 400 = el request esta MAL FORMADO (campo vacio, tipo incorrecto). El
 *          cliente puede arreglarlo cambiando el JSON.
 *  - 422 = el request esta BIEN, pero la operacion no se puede completar
 *          por reglas del negocio (cupo agotado, duplicado, etc.).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String m) { super(m); }
}
