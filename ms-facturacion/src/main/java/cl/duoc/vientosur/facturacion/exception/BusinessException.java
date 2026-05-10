package cl.duoc.vientosur.facturacion.exception;

/**
 * Excepcion de dominio "REGLA DE NEGOCIO VIOLADA".
 *
 * Se lanza cuando los datos son sintacticamente correctos pero no se
 * pueden procesar por una regla del dominio:
 *  - El contrato no existe o no esta ACTIVO.
 *  - El consumo facturado excede el saldo del PPA (regla R4).
 *  - La factura ya fue anulada y se intenta anularla de nuevo.
 *
 * El GlobalExceptionHandler la traduce a HTTP 422 Unprocessable Entity.
 *
 * 400 vs 422:
 *  - 400 = el formato del request es invalido (campo vacio, regex no cumple).
 *  - 422 = el formato esta bien, pero la operacion no es posible por reglas.
 */
public class BusinessException extends RuntimeException { public BusinessException(String m) { super(m); } }
