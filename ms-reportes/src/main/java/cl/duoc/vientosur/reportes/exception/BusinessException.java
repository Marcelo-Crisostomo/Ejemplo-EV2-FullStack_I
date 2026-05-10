package cl.duoc.vientosur.reportes.exception;

/**
 * EXCEPCION DE DOMINIO - BusinessException
 *
 * Representa la violacion de una REGLA DE NEGOCIO. Por ejemplo: intentar
 * generar un reporte para un periodo futuro, o duplicar un reporte que ya
 * existe (si se agrega esa regla mas adelante).
 *
 * Se diferencia de ResourceNotFoundException en el codigo HTTP que produce:
 *  - ResourceNotFoundException -> 404 (no existe).
 *  - BusinessException         -> 422 (existe pero la operacion es invalida).
 *
 * El GlobalExceptionHandler la captura y responde HTTP 422 Unprocessable
 * Entity con el mensaje de error.
 */
public class BusinessException extends RuntimeException { public BusinessException(String m) { super(m); } }
