package cl.duoc.vientosur.inventario.exception;

/**
 * Excepcion de dominio que indica "el recurso solicitado no existe".
 *
 * Se lanza tipicamente desde el Service cuando se busca un componente
 * o solicitud por id/codigo y no aparece. El GlobalExceptionHandler la
 * captura y la traduce a HTTP 404 Not Found.
 *
 * EXTIENDE RuntimeException (unchecked):
 *  - No obliga a declarar "throws" en cada metodo que la lance.
 *  - Spring la maneja sin problema y permite el rollback automatico de
 *    transacciones (si hubiera BD).
 *
 * USO:
 *      componenteRepo.findByCodigo(codigo)
 *          .orElseThrow(() -> new ResourceNotFoundException("Componente no encontrado codigo=" + codigo));
 */
public class ResourceNotFoundException extends RuntimeException { public ResourceNotFoundException(String m) { super(m); } }
