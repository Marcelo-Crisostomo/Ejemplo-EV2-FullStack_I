package cl.duoc.vientosur.alertas.exception;

/**
 * Excepcion del dominio para senalizar que una REGLA DE NEGOCIO se rompio.
 *
 * USO TIPICO EN ESTE MS:
 *  - Intentar cerrar una alerta que ya esta CERRADA.
 *  - Cualquier invariante de negocio que no se pueda cumplir aunque el
 *    request sea sintacticamente correcto.
 *
 * EL HANDLER GLOBAL la traduce a HTTP 422 Unprocessable Entity.
 *
 * 400 vs 422 (importante para la defensa):
 *  - 400 Bad Request: el formato del request es invalido (campo vacio,
 *    tipo erroneo, valor fuera de rango). El cliente puede corregirlo
 *    cambiando el JSON.
 *  - 422 Unprocessable Entity: el formato es correcto pero la operacion
 *    viola una regla del dominio. El cliente entiende la peticion pero
 *    no se puede procesar en el estado actual del sistema.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String m) { super(m); }
}
