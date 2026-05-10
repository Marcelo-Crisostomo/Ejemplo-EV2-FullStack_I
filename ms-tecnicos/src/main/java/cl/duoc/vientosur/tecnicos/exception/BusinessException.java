package cl.duoc.vientosur.tecnicos.exception;

/**
 * Excepcion del dominio para senalizar que una REGLA DE NEGOCIO se rompio.
 *
 * USO TIPICO EN ESTE MS:
 *  - Intentar crear un tecnico con un RUT ya existente.
 *  - Cualquier invariante del dominio que no se pueda cumplir aunque el
 *    request sea sintacticamente correcto.
 *
 * EL HANDLER GLOBAL la traduce a HTTP 422 Unprocessable Entity.
 *
 * 400 vs 422:
 *  - 400 Bad Request: el formato del request es invalido (campo vacio,
 *    tipo erroneo, RUT con formato incorrecto). El cliente puede corregir
 *    el JSON.
 *  - 422 Unprocessable Entity: el formato esta bien pero la operacion
 *    viola una regla del dominio (RUT duplicado).
 */
public class BusinessException extends RuntimeException { public BusinessException(String m) { super(m); } }
