package cl.duoc.vientosur.tecnicos.exception;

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
 * "Red de seguridad" del MS: cualquier excepcion no atrapada en
 * Controller/Service/Repository llega aqui. Aqui decidimos el codigo HTTP
 * y construimos el ApiError que se envia como JSON.
 *
 * @ControllerAdvice aplica este manejo a TODOS los controladores del MS
 * sin necesidad de repetir try/catch en cada endpoint.
 *
 * MAPEO EXCEPCION -> CODIGO HTTP (importante para la defensa):
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity
 *  - MethodArgumentNotValidException  -> 400 Bad Request (Bean Validation @Valid)
 *  - ConstraintViolationException     -> 400 Bad Request (@Validated)
 *  - Exception                        -> 500 Internal Server Error (catch-all)
 *
 * NIVELES DE LOG:
 *  - WARN para 4xx (situaciones esperables: cliente envia algo invalido).
 *  - ERROR para 500 (bug o falla del entorno: requiere atencion).
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 404 - recurso solicitado no existe. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404,"Not Found",ex.getMessage(),req.getRequestURI(),null));
    }

    /** 422 - regla de negocio violada (ej. RUT duplicado). */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422,"Unprocessable Entity",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * 400 - Bean Validation en el body falla (@Valid sobre @RequestBody).
     * Recorremos cada FieldError y armamos una lista "campo: mensaje".
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Errores de validacion",req.getRequestURI(),errs));
    }

    /**
     * 400 - Constraint Violation sobre @PathVariable o @RequestParam
     * cuando el controlador esta @Validated.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath()+": "+v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Restriccion violada",req.getRequestURI(),errs));
    }

    /**
     * 500 - catch-all para excepciones no contempladas.
     * Loguea como ERROR con stack trace completo (tercer argumento "ex")
     * porque indica un problema serio que requiere investigacion.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500,"Internal Server Error",ex.getMessage(),req.getRequestURI(),null));
    }
}
