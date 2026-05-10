package cl.duoc.vientosur.inyeccion.exception;

/**
 * EXCEPCION DE DOMINIO - ResourceNotFoundException
 *
 * Se lanza cuando se intenta acceder a una inyeccion que no existe (id no
 * registrado en el repositorio). Extiende RuntimeException para que NO sea
 * checked: asi no obliga a declarar throws en cada metodo del Service.
 *
 * COMO SE USA:
 *  - El Service la lanza:
 *      throw new ResourceNotFoundException("Inyeccion no encontrada id=" + id);
 *  - El GlobalExceptionHandler la captura y devuelve HTTP 404 Not Found.
 *
 * POR QUE UNA EXCEPCION PROPIA Y NO NoSuchElementException:
 *  - Tener excepciones del dominio en este paquete facilita mapearlas a
 *    codigos HTTP especificos en un solo lugar.
 *  - El nombre comunica la intencion: "esto es un 404 logico", no un bug.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String m) { super(m); }
}
