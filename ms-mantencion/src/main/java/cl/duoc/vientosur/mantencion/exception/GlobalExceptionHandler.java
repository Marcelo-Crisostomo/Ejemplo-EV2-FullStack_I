package cl.duoc.vientosur.mantencion.exception;

import jakarta.validation.ConstraintViolationException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

/**
 * MANEJADOR GLOBAL DE EXCEPCIONES - GlobalExceptionHandler
 *
 * Es la "red de seguridad" del MS: cualquier excepcion que se lance
 * en cualquier capa (Controller/Service/Repository/Client) y no se
 * atrape, llega aqui. En este punto decidimos que codigo HTTP devolver
 * y que mensaje mostrar al cliente.
 *
 * ANOTACION @ControllerAdvice:
 *  - Aplica a TODOS los controladores del MS sin tener que repetir
 *    try/catch en cada metodo del Controller.
 *  - Centraliza el manejo de errores -> codigo limpio y consistente.
 *
 * MAPEO DE EXCEPCIONES -> HTTP (importante para la defensa tecnica):
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity
 *      (lo lanzan R2/R3/R5 cuando se violan)
 *  - MethodArgumentNotValidException  -> 400 Bad Request
 *      (validacion @Valid sobre @RequestBody fallo)
 *  - ConstraintViolationException     -> 400 Bad Request
 *      (validacion en @PathVariable / @RequestParam fallo)
 *  - Exception (catch-all)            -> 500 Internal Server Error
 *      (bug, fallo del sistema, NPE, etc.)
 *
 * POR QUE 400 vs 422:
 *  - 400 = el formato/sintaxis del request es invalido (campo vacio,
 *          tipo erroneo, fuera de rango). El cliente puede corregirlo.
 *  - 422 = el formato esta bien, pero viola una regla de negocio.
 *          El cliente entiende la peticion pero la operacion no se
 *          puede completar. Tipico en R2/R3/R5.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja "recurso no encontrado". Loguea como WARN porque no es
     * un fallo del sistema; es un caso normal cuando el cliente
     * consulta un id que no existe.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404,"Not Found",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * Maneja violaciones de reglas de negocio (R2/R3/R5).
     * Esta es la excepcion mas relevante de este MS porque es la que
     * disparan las validaciones cruzadas con ms-tecnicos, ms-inventario
     * y ms-generadores.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422,"Unprocessable Entity",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * Maneja errores de Bean Validation cuando se usa @Valid sobre
     * @RequestBody (DTO). Recorre cada FieldError y lo concatena con
     * formato "campo: mensaje" para que el cliente sepa exactamente
     * que validar.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Errores de validacion",req.getRequestURI(),errs));
    }

    /**
     * Maneja errores de validacion sobre @RequestParam o @PathVariable
     * (cuando el controlador o el service esta anotado con @Validated).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath()+": "+v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Restriccion violada",req.getRequestURI(),errs));
    }

    /**
     * Catch-all para cualquier excepcion no contemplada. Loguea como
     * ERROR (es un problema serio: bug, NPE, fallo de entorno).
     *
     * En produccion conviene NO devolver el mensaje original al cliente
     * para no exponer detalles internos (stack traces, paths, etc.).
     * Aqui lo hacemos por simplicidad academica.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500,"Internal Server Error",ex.getMessage(),req.getRequestURI(),null));
    }
}
