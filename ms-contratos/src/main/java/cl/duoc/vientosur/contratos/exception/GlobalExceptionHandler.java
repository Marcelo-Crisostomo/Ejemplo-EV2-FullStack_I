package cl.duoc.vientosur.contratos.exception;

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
 * en el Controller, Service o Repository que no se atrape llega aqui.
 * Aqui decidimos que codigo HTTP devolver y que mensaje mostrar al cliente.
 *
 * ANOTACION @ControllerAdvice:
 *  - Aplica a TODOS los controladores del MS sin tener que repetir logica.
 *  - Centraliza el manejo de errores -> codigo limpio y respuestas consistentes.
 *
 * MAPEO DE EXCEPCIONES -> CODIGOS HTTP:
 *  - ResourceNotFoundException        -> 404 Not Found
 *  - BusinessException                -> 422 Unprocessable Entity (incluye R4)
 *  - MethodArgumentNotValidException  -> 400 Bad Request (Bean Validation @Valid)
 *  - ConstraintViolationException     -> 400 Bad Request (validacion en parametros)
 *  - Exception (catch-all)            -> 500 Internal Server Error
 *
 * 400 vs 422 (clave para entender el manejo de errores REST):
 *  - 400 = el formato/sintaxis del request es invalido (campo vacio, tipo
 *          erroneo, fuera de rango). El cliente puede corregirlo cambiando
 *          el JSON enviado.
 *  - 422 = el formato es correcto, pero viola una regla de negocio
 *          (numero duplicado, contrato sin saldo R4, contrato no ACTIVO).
 *          El servidor entiende la peticion pero no puede completarla.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja "recurso no encontrado". Loguea como WARN porque NO es un fallo
     * grave del sistema: es esperable que el cliente pida un id inexistente
     * de vez en cuando.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404,"Not Found",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * Maneja violaciones de reglas de negocio del dominio (incluida la R4).
     * Devuelve 422 para que el cliente sepa que el request era valido pero
     * no se pudo procesar por una restriccion semantica.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422,"Unprocessable Entity",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * Maneja errores de Bean Validation (@Valid sobre @RequestBody).
     * Recorre cada FieldError y arma una lista "campo: mensaje" para
     * que el cliente sepa exactamente que campos vienen mal.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Errores de validacion",req.getRequestURI(),errs));
    }

    /**
     * Maneja violaciones de validacion sobre @RequestParam o @PathVariable
     * (cuando el bean esta anotado con @Validated).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath()+": "+v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Restriccion violada",req.getRequestURI(),errs));
    }

    /**
     * Catch-all para excepciones no contempladas. Loguea como ERROR (con
     * stack trace completo) porque indica un bug o un fallo del entorno.
     * En produccion conviene NO devolver el mensaje original al cliente
     * para no exponer detalles internos; aqui lo hacemos por simplicidad academica.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500,"Internal Server Error",ex.getMessage(),req.getRequestURI(),null));
    }
}
