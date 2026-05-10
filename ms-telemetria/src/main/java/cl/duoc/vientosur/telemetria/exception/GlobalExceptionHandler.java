package cl.duoc.vientosur.telemetria.exception;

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
 * MANEJADOR GLOBAL DE EXCEPCIONES
 *
 * Esta clase es la "red de seguridad" del MS: cualquier excepcion lanzada
 * en cualquier capa (Controller/Service/Client/Repository) llega aqui si
 * no se atrapa antes. Aqui decidimos el codigo HTTP y el cuerpo del error
 * que recibira el cliente.
 *
 * @ControllerAdvice:
 *  - Aplica a TODOS los @RestController del MS, sin tener que repetir
 *    try/catch en cada endpoint.
 *  - Centraliza el manejo de errores -> consistencia y codigo limpio.
 *
 * MAPEO DE EXCEPCIONES -> CODIGOS HTTP:
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity
 *  - MethodArgumentNotValidException  -> 400 Bad Request (Bean Validation @Valid)
 *  - ConstraintViolationException     -> 400 Bad Request (@Validated en parametros)
 *  - Exception (catch-all)            -> 500 Internal Server Error
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Recurso pedido no existe -> 404. Loguea WARN porque es situacion normal. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404, "Not Found", ex.getMessage(), req.getRequestURI(), null));
    }

    /** Regla de negocio violada -> 422. Por ejemplo: generador inexistente al registrar lectura. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422, "Unprocessable Entity", ex.getMessage(), req.getRequestURI(), null));
    }

    /**
     * Validacion de @RequestBody (con @Valid sobre el DTO) fallo.
     * Recorremos los errores de campo y los devolvemos en "detalles" para
     * que el cliente sepa exactamente que campo arreglar.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400, "Bad Request", "Errores de validacion", req.getRequestURI(), errs));
    }

    /** Validacion de @RequestParam o @PathVariable fallo (cuando se anota @Validated). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400, "Bad Request", "Restriccion violada", req.getRequestURI(), errs));
    }

    /**
     * Catch-all: cualquier excepcion no contemplada cae aqui.
     * Loguea como ERROR (es algo serio: bug, fallo de red, NPE, etc.)
     * y devuelve 500. En produccion conviene NO incluir el mensaje original
     * en la respuesta para no exponer detalles internos.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500, "Internal Server Error", ex.getMessage(), req.getRequestURI(), null));
    }
}
