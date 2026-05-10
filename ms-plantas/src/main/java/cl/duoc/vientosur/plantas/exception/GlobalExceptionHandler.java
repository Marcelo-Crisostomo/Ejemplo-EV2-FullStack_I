package cl.duoc.vientosur.plantas.exception;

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
import java.util.stream.Collectors;

/**
 * MANEJADOR GLOBAL DE EXCEPCIONES
 *
 * Esta clase es la "red de seguridad" del MS: cualquier excepcion que se
 * lance en cualquier capa (Controller/Service/Repository) y no se atrape,
 * llega aqui. Aqui decidimos que codigo HTTP devolver y que mensaje mostrar.
 *
 * ANOTACION @ControllerAdvice:
 *  - Aplica a TODOS los controladores del MS sin tener que repetir codigo.
 *  - Centraliza el manejo de errores -> codigo limpio y consistente.
 *
 * COMO FUNCIONA:
 *  - Cada metodo @ExceptionHandler(X.class) le dice a Spring:
 *    "si en cualquier endpoint se lanza una excepcion del tipo X,
 *    ejecuta este metodo y usa su retorno como respuesta HTTP".
 *
 * MAPEO DE EXCEPCIONES -> CODIGOS HTTP (importante para la defensa):
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity
 *  - MethodArgumentNotValidException  -> 400 Bad Request (Bean Validation @Valid)
 *  - ConstraintViolationException     -> 400 Bad Request (@Validated en parametros)
 *  - Exception (catch-all)            -> 500 Internal Server Error
 *
 * POR QUE 400 vs 422:
 *  - 400 = el formato/sintaxis del request es invalido (campo vacio,
 *          tipo erroneo, fuera de rango). El cliente puede corregirlo.
 *  - 422 = el formato esta bien, pero viola una regla de negocio
 *          (nombre duplicado, contrato sin saldo). El cliente entiende
 *          la peticion pero la operacion no se puede completar.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja "recurso no encontrado". Loguea como WARN (no es un fallo
     * grave del sistema; es una situacion normal cuando el cliente pide
     * algo que no existe).
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("Recurso no encontrado en {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ApiError(404, "Not Found", ex.getMessage(), req.getRequestURI(), null));
    }

    /** Maneja violaciones de reglas de negocio del dominio. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest req) {
        log.warn("Regla de negocio violada en {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(
                new ApiError(422, "Unprocessable Entity", ex.getMessage(), req.getRequestURI(), null));
    }

    /**
     * Maneja errores de validacion de Bean Validation cuando se usa
     * @Valid sobre @RequestBody. Recorre los errores de cada campo y los
     * concatena en una lista legible.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        // Cada FieldError tiene el nombre del campo y el mensaje del @NotBlank/@Pattern/etc.
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.toList());
        log.warn("Validacion fallida en {}: {}", req.getRequestURI(), errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(400, "Bad Request", "Errores de validacion", req.getRequestURI(), errors));
    }

    /**
     * Maneja errores de validacion sobre @RequestParam o @PathVariable
     * (cuando el controlador o el service esta anotado con @Validated).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errors = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.toList());
        log.warn("Constraint violation en {}: {}", req.getRequestURI(), errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(400, "Bad Request", "Restriccion violada", req.getRequestURI(), errors));
    }

    /**
     * Catch-all para cualquier excepcion no contemplada. Loguea como ERROR
     * (esto SI es un problema serio: o hay un bug, o algo del entorno fallo).
     *
     * En produccion conviene NO devolver el mensaje original al cliente
     * para no exponer detalles internos (stack traces, paths, etc.).
     * Aqui lo hacemos por simplicidad academica.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Error inesperado en {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ApiError(500, "Internal Server Error", ex.getMessage(), req.getRequestURI(), null));
    }
}
