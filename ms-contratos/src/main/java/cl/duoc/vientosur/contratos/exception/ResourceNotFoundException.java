package cl.duoc.vientosur.contratos.exception;

/**
 * EXCEPCION DE DOMINIO - ResourceNotFoundException
 *
 * Se lanza cuando se intenta acceder a un recurso que no existe (por ejemplo,
 * un contrato con un id inexistente). Extiende RuntimeException para que
 * NO sea checked: asi no obliga a declarar throws en cada metodo del Service.
 *
 * COMO SE USA:
 *  - El Service la lanza:
 *      throw new ResourceNotFoundException("Contrato no encontrado id=" + id);
 *  - El GlobalExceptionHandler la captura y devuelve HTTP 404 Not Found.
 *
 * POR QUE UNA EXCEPCION PROPIA Y NO NoSuchElementException:
 *  - Tener excepciones del dominio (en este paquete exception) facilita
 *    mapearlas a codigos HTTP especificos en un solo lugar.
 *  - El nombre comunica la intencion: "esto es un 404 logico", no un bug.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String m) { super(m); }
}
