package cl.duoc.vientosur.generadores.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MODELO DE ERROR ESTANDAR - ApiError
 *
 * Esta clase define el FORMATO unico que tendran TODAS las respuestas de
 * error del MS. Asi, cualquier consumidor (frontend, otro MS, Postman)
 * sabe siempre que esperar cuando algo falla.
 *
 * VENTAJAS DE TENER UN FORMATO UNICO DE ERROR:
 *  1. El frontend puede tener un solo "manejador de errores" que entiende
 *     este shape y muestra mensajes coherentes al usuario.
 *  2. Si en el futuro agregamos correlationId, traceId, etc., se hace en
 *     un solo lugar y todos los errores lo ganan automaticamente.
 *  3. Facilita el debugging: timestamp + path + mensaje en cada error.
 *
 * EJEMPLO DE RESPUESTA JSON:
 *      {
 *          "status": 404,
 *          "error": "Not Found",
 *          "message": "Generador no encontrado id=99",
 *          "path": "/api/v1/generadores/99",
 *          "timestamp": "2025-05-05T12:34:56.789",
 *          "detalles": null
 *      }
 *
 * CAMPOS:
 *  - status   : codigo HTTP numerico (404, 422, 500, etc.).
 *  - error    : breve descripcion textual ("Not Found", "Bad Request").
 *  - message  : mensaje legible para el desarrollador/usuario.
 *  - path     : URI donde ocurrio el error (util para logs).
 *  - timestamp: momento exacto del error (LocalDateTime es serializable
 *               por Jackson como ISO-8601 si se configura el modulo JSR310).
 *  - detalles : lista opcional con los errores campo a campo en validaciones.
 */
public class ApiError {
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private List<String> detalles;

    // El constructor recibe los datos del error y deja el timestamp en
    // "ahora" automaticamente, para que quien lo construya no tenga que
    // preocuparse de pasarselo.
    public ApiError(int status, String error, String message, String path, List<String> detalles) {
        this.status = status; this.error = error; this.message = message;
        this.path = path; this.timestamp = LocalDateTime.now(); this.detalles = detalles;
    }

    // Solo getters: el objeto es de "solo lectura" desde fuera.
    // Jackson los usa para serializar a JSON.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
