package cl.duoc.vientosur.facturacion.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ApiError - representacion estandarizada de un error en la API.
 *
 * Cuando el GlobalExceptionHandler captura una excepcion, construye una
 * instancia de esta clase y la devuelve como JSON. Asi el cliente
 * (Postman, frontend) recibe SIEMPRE la misma estructura de error y
 * puede manejarla de forma uniforme.
 *
 * CAMPOS:
 *  - status: codigo HTTP numerico (404, 422, 400, 500).
 *  - error: nombre legible del codigo ("Not Found", "Bad Request").
 *  - message: descripcion puntual del error.
 *  - path: URI donde ocurrio el error (util para depurar).
 *  - timestamp: cuando ocurrio el error (UTC del servidor).
 *  - detalles: lista opcional con errores por campo (Bean Validation).
 *
 * EJEMPLO DE JSON DE SALIDA (error 422 por R4):
 *  {
 *    "status": 422,
 *    "error": "Unprocessable Entity",
 *    "message": "ms-contratos rechazo el consumo: ...",
 *    "path": "/api/v1/facturas",
 *    "timestamp": "2026-04-15T10:30:00",
 *    "detalles": null
 *  }
 */
public class ApiError {
    // Codigo HTTP numerico (ej. 404, 422).
    private int status;
    // Nombre del codigo HTTP (ej. "Not Found").
    private String error;
    // Mensaje de error orientado al cliente.
    private String message;
    // URI donde se origino el error.
    private String path;
    // Marca de tiempo del error.
    private LocalDateTime timestamp;
    // Detalles adicionales (lista de errores por campo en validaciones).
    private List<String> detalles;

    /** Constructor que setea timestamp automaticamente con LocalDateTime.now(). */
    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }

    // Getters - Jackson los usa para serializar a JSON.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
