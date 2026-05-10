package cl.duoc.vientosur.generadores.exception;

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
 * Esta clase es la "red de seguridad" del MS: cualquier excepcion que se
 * lance en cualquier capa (Controller/Service/Repository/Client) y no se
 * atrape, llega aqui. Aqui decidimos que codigo HTTP devolver y que
 * mensaje mostrar al cliente.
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
 *          (codigo duplicado, planta inexistente). El cliente entiende
 *          la peticion pero la operacion no se puede completar.
 *
 * NIVELES DE LOG:
 *  - WARN para errores "esperables" (recurso no encontrado, validacion).
 *  - ERROR para los inesperados (catch-all): probablemente sean bugs.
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
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404, "Not Found", ex.getMessage(), req.getRequestURI(), null));
    }

    /** Maneja violaciones de reglas de negocio del dominio. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422, "Unprocessable Entity", ex.getMessage(), req.getRequestURI(), null));
    }

    /**
     * Maneja errores de validacion de Bean Validation cuando se usa
     * @Valid sobre @RequestBody. Recorre los errores de cada campo y los
     * concatena en una lista legible que viaja en el campo "detalles"
     * del ApiError.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        // Cada FieldError tiene el nombre del campo y el mensaje del @NotBlank/@Pattern/etc.
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400, "Bad Request", "Errores de validacion", req.getRequestURI(), errs));
    }

    /**
     * Maneja errores de validacion sobre @RequestParam o @PathVariable
     * (cuando el controlador o el service esta anotado con @Validated).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400, "Bad Request", "Restriccion violada", req.getRequestURI(), errs));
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
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500, "Internal Server Error", ex.getMessage(), req.getRequestURI(), null));
    }
}
