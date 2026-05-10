package cl.duoc.vientosur.mantencion.exception;

/**
 * EXCEPCION DE DOMINIO - BusinessException
 *
 * Se lanza desde el Service cuando una REGLA DE NEGOCIO se viola.
 * En este MS especificamente, la usan las tres reglas estrella:
 *
 *  - R5 (tecnico no certificado para tipoPlanta).
 *  - R3 (CORRECTIVA sin codigoComponenteRequerido).
 *  - R2 (intentar iniciar una orden no ACTIVA o cerrar una ya CERRADA).
 *
 * Tambien se usa para fallos de los microservicios externos
 * (ms-tecnicos no disponible, ms-inventario no responde, etc.) porque
 * desde el punto de vista del cliente final son errores de "operacion
 * imposible de completar".
 *
 * EXTIENDE RuntimeException (unchecked):
 *  - No fuerza declarar "throws ..." en cada metodo.
 *  - Se traduce centralizadamente en GlobalExceptionHandler.
 *
 * SEMANTICA HTTP:
 *  - Siempre se mapea a 422 Unprocessable Entity.
 *  - DIFERENCIA CON 400: el formato/sintaxis del request es valido
 *    (ya paso @Valid del DTO), pero la operacion viola una regla de
 *    negocio. El cliente entiende la peticion pero no se puede
 *    procesar tal cual.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String m) { super(m); }
}
