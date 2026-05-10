package cl.duoc.vientosur.plantas.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Modelo de RESPUESTA DE ERROR estandarizada.
 *
 * Cuando ocurre cualquier excepcion en el MS, el GlobalExceptionHandler
 * arma uno de estos objetos y lo serializa como JSON. Asi el cliente
 * (frontend, Postman) recibe siempre la misma estructura para los errores.
 *
 * Ejemplo de JSON resultante:
 *   {
 *     "status": 422,
 *     "error": "Unprocessable Entity",
 *     "message": "Ya existe una planta con el nombre: ...",
 *     "path": "/api/v1/plantas",
 *     "timestamp": "2026-05-04T10:32:18.4521",
 *     "detalles": null
 *   }
 *
 * Para errores de validacion (HTTP 400), el campo "detalles" trae la
 * lista de campos fallidos:
 *   "detalles": ["nombre: El nombre es obligatorio", "latitud: ..."]
 *
 * Tener un formato unificado de error es CLAVE para una buena API REST
 * y es uno de los puntos que evalua la rubrica.
 */
public class ApiError {
    private int status;             // Codigo HTTP (400, 404, 422, 500).
    private String error;           // Texto del codigo HTTP ("Bad Request", "Not Found").
    private String message;         // Mensaje legible para humanos.
    private String path;            // URI donde ocurrio el error.
    private LocalDateTime timestamp;// Cuando ocurrio (util para debug).
    private List<String> detalles;  // Lista opcional de errores de validacion.

    public ApiError(int status, String error, String message, String path, List<String> detalles) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now();
        this.detalles = detalles;
    }

    // Solo getters: el ApiError es inmutable una vez construido.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
