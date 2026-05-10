package cl.duoc.vientosur.reportes.exception;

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
 * Es la "red de seguridad" del MS de reportes. Cualquier excepcion lanzada
 * en cualquier capa (Controller/Service/Client) que NO se atrape, llega aqui.
 * Aqui decidimos que codigo HTTP devolver y que estructura usar (ApiError).
 *
 * @ControllerAdvice = aplica a TODOS los controladores del MS sin necesidad
 * de duplicar try/catch. Centraliza el manejo de errores.
 *
 * MAPEO EXCEPCION -> CODIGO HTTP:
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity
 *  - MethodArgumentNotValidException  -> 400 Bad Request (Bean Validation @Valid)
 *  - ConstraintViolationException     -> 400 Bad Request (parametros @Validated)
 *  - Exception (catch-all)            -> 500 Internal Server Error
 *
 * 400 vs 422:
 *  - 400 = sintaxis/formato incorrecto (campo vacio, valor fuera de rango).
 *  - 422 = formato OK pero la operacion viola una regla de negocio.
 *
 * IMPORTANCIA EN UN MS DE CONSOLIDACION:
 *  Si uno de los 3 clientes WebClient lanza una excepcion no controlada
 *  (algo raro porque cada cliente atrapa sus propios errores), este handler
 *  evita que el cliente final reciba un stack trace y entrega un 500 limpio.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja "recurso no encontrado" -> HTTP 404. Se loguea como WARN porque
     * es una situacion normal del flujo (el cliente pidio un id que no existe),
     * no un fallo del sistema.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404,"Not Found",ex.getMessage(),req.getRequestURI(),null));
    }
    /** Maneja violaciones de reglas de negocio -> HTTP 422. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422,"Unprocessable Entity",ex.getMessage(),req.getRequestURI(),null));
    }
    /**
     * Maneja errores de @Valid en @RequestBody (DTO con anotaciones).
     * Recorre los FieldError y arma una lista "campo: mensaje" para que el
     * cliente vea exactamente que falla.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Errores de validacion",req.getRequestURI(),errs));
    }
    /**
     * Maneja errores de @Validated en @RequestParam o @PathVariable.
     * Por ejemplo, si en el futuro agregamos validacion sobre un parametro
     * de query string, esta excepcion se dispara.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath()+": "+v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Restriccion violada",req.getRequestURI(),errs));
    }
    /**
     * Catch-all para cualquier excepcion no contemplada -> HTTP 500.
     * Se loguea como ERROR (esto SI es un problema serio: bug en el codigo
     * o algo del entorno fallo). Incluimos la excepcion completa en el log
     * para tener stack trace en el archivo de logs.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500,"Internal Server Error",ex.getMessage(),req.getRequestURI(),null));
    }
}
