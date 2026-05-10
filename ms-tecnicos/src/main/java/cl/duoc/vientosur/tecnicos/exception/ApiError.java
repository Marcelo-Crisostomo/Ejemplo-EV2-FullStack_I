package cl.duoc.vientosur.tecnicos.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ApiError - Modelo de respuesta de error uniforme para toda la API.
 *
 * Lo construye el GlobalExceptionHandler a partir de la excepcion
 * capturada y se envia como JSON al cliente. Tener un formato unico de
 * error es buena practica REST y la rubrica del docente lo exige.
 *
 * CAMPOS:
 *  - status: codigo HTTP numerico (404, 422, 400, 500).
 *  - error: nombre del codigo HTTP ("Not Found", ...).
 *  - message: mensaje principal legible para humanos.
 *  - path: URL donde ocurrio el error (debugging).
 *  - timestamp: cuando ocurrio (auditoria, asignado en el constructor).
 *  - detalles: lista opcional de detalles (ej. errores por campo).
 *
 * EJEMPLO DE JSON GENERADO:
 *  {
 *    "status": 422,
 *    "error": "Unprocessable Entity",
 *    "message": "Ya existe un tecnico con RUT 11111111-1",
 *    "path": "/api/v1/tecnicos",
 *    "timestamp": "2026-05-05T10:30:00",
 *    "detalles": null
 *  }
 */
public class ApiError {
    private int status; private String error; private String message; private String path;
    private LocalDateTime timestamp; private List<String> detalles;

    // timestamp se setea automaticamente a "ahora" para que el handler
    // no tenga que pasarlo siempre.
    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }

    // Getters: usados por Jackson para serializar a JSON.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
