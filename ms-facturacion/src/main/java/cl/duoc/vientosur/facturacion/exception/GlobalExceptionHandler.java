package cl.duoc.vientosur.facturacion.exception;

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
 * Red de seguridad del MS: cualquier excepcion lanzada en Controller,
 * Service o Repository que no se atrape, llega aqui. Centraliza el
 * mapeo "excepcion -> codigo HTTP + JSON de error".
 *
 * @ControllerAdvice:
 *  - Aplica a TODOS los controladores del MS sin repetir codigo en cada uno.
 *  - Cada metodo @ExceptionHandler(X.class) le dice a Spring:
 *    "si en cualquier endpoint se lanza una excepcion del tipo X,
 *    ejecuta este metodo y usa su retorno como respuesta HTTP".
 *
 * MAPEO PARA ms-facturacion:
 *  - ResourceNotFoundException        -> 404 Not Found
 *      (factura no existe)
 *  - BusinessException                -> 422 Unprocessable Entity
 *      (contrato no ACTIVO, consumo excede saldo R4, factura ya anulada,
 *       ms-contratos no disponible)
 *  - MethodArgumentNotValidException  -> 400 Bad Request
 *      (DTO con campos invalidos: @Valid sobre @RequestBody)
 *  - ConstraintViolationException     -> 400 Bad Request
 *      (parametros con @Validated, ej. @PathVariable invalido)
 *  - Exception (catch-all)            -> 500 Internal Server Error
 *      (bug, fallo del entorno, NPE, etc.)
 *
 * 400 vs 422 (clave para la defensa):
 *  - 400 = problema de FORMATO del request (cliente puede corregir).
 *  - 422 = formato OK pero viola REGLA DE NEGOCIO (incluye R4).
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Recurso no encontrado -> 404. Loguea WARN porque NO es un fallo
     * grave: es esperable que un cliente consulte ids que no existen.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("404 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(404).body(new ApiError(404,"Not Found",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * Regla de negocio violada -> 422.
     * Casos tipicos en este MS: contrato no ACTIVO, R4 violada por
     * ms-contratos, factura ya ANULADA.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
        log.warn("422 {}: {}", req.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError(422,"Unprocessable Entity",ex.getMessage(),req.getRequestURI(),null));
    }

    /**
     * Error de validacion del @RequestBody (Bean Validation con @Valid).
     * Recorre los FieldError del BindingResult y los devuelve en la lista
     * "detalles" para que el cliente sepa exactamente que campo fallo.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> errs = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        log.warn("400 {}: {}", req.getRequestURI(), errs);
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Errores de validacion",req.getRequestURI(),errs));
    }

    /**
     * Error de validacion sobre @RequestParam o @PathVariable cuando el
     * controlador o el service esta anotado con @Validated.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraint(ConstraintViolationException ex, HttpServletRequest req) {
        List<String> errs = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath()+": "+v.getMessage()).toList();
        return ResponseEntity.badRequest().body(new ApiError(400,"Bad Request","Restriccion violada",req.getRequestURI(),errs));
    }

    /**
     * Catch-all para excepciones no contempladas. Loguea ERROR porque
     * SI es un problema serio: hay un bug o algo del entorno fallo.
     *
     * Buena practica de produccion: NO retornar el ex.getMessage() al
     * cliente para no exponer detalles internos. Aqui lo hacemos por
     * conveniencia academica.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) {
        log.error("500 {}: {}", req.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(500).body(new ApiError(500,"Internal Server Error",ex.getMessage(),req.getRequestURI(),null));
    }
}
