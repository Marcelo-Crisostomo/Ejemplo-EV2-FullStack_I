package cl.duoc.vientosur.alertas.exception;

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
 * "Red de seguridad" del MS. Cualquier excepcion lanzada en cualquier capa
 * (Controller/Service/Repository) que no se atrape, llega aqui. Aqui
 * decidimos que codigo HTTP devolver y que JSON construir como respuesta.
 *
 * @ControllerAdvice: aplica a TODOS los controladores del MS, evitando
 * repetir try/catch en cada endpoint.
 *
 * MAPEO EXCEPCION -> CODIGO HTTP:
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity
 *  - MethodArgumentNotValidException  -> 400 Bad Request (Bean Validation @Valid)
 *  - ConstraintViolationException     -> 400 Bad Request (@Validated en parametros)
 *  - Exception                        -> 500 Internal Server Error (catch-all)
 *
 * POR QUE LOGUEAR DISTINTO SEGUN EL TIPO:
 *  - 404 / 422 / 400 son situaciones esperables (cliente envia algo
 *    incorrecto). Loguear como WARN.
 *  - 500 indica un bug o falla del entorno. Loguear como ERROR para que
 *    aparezca destacado en herramientas de monitoreo.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 404 - el cliente pidio un recurso inexistente. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404,"Not Found",ex.getMessage(),req.getRequestURI(),null));
    }

    /** 422 - el formato esta bien pero se rompe una regla del dominio. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422,"Unprocessable Entity",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * 400 - errores de Bean Validation sobre @RequestBody (cuando un
     * @Valid falla en el body del POST/PUT). Recorremos cada FieldError
     * y armamos una lista legible "campo: mensaje".
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Errores de validacion",req.getRequestURI(),errs));
    }

    /**
     * 400 - errores de validacion sobre @PathVariable o @RequestParam
     * (cuando el controlador esta @Validated y un parametro viola una
     * restriccion como @Min, @Pattern, etc.).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath()+": "+v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Restriccion violada",req.getRequestURI(),errs));
    }

    /**
     * 500 - catch-all para excepciones no contempladas.
     * Loguea como ERROR (con stack trace completo via tercer argumento "ex")
     * porque indica un problema serio: bug, NullPointerException no manejada,
     * recurso externo caido, etc.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500,"Internal Server Error",ex.getMessage(),req.getRequestURI(),null));
    }
}
