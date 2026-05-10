package cl.duoc.vientosur.telemetria.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MODELO DE ERROR ESTANDAR PARA LA API
 *
 * Esta clase representa el JSON que devolvemos al cliente cada vez que
 * ocurre un error (404, 422, 400, 500). Tener un formato unificado de
 * error es una buena practica REST: el cliente sabe que esperar y puede
 * mostrar mensajes consistentes al usuario final.
 *
 * EJEMPLO DE JSON RESULTANTE:
 *  {
 *    "status": 422,
 *    "error": "Unprocessable Entity",
 *    "message": "Generador id=99 no existe",
 *    "path": "/api/v1/telemetria",
 *    "timestamp": "2025-05-05T12:34:56",
 *    "detalles": null
 *  }
 *
 * CAMPOS:
 *  - status: codigo HTTP numerico (404, 422, 400, 500).
 *  - error: codigo HTTP textual (Not Found, Unprocessable Entity, etc.).
 *  - message: mensaje legible para el usuario o desarrollador.
 *  - path: ruta del endpoint que fallo (util para diagnostico).
 *  - timestamp: cuando ocurrio el error (LocalDateTime se serializa a ISO).
 *  - detalles: lista opcional con detalles por campo (cuando son errores
 *    de validacion). Si no aplica, va null.
 */
public class ApiError {
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private List<String> detalles;

    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status = s; this.error = e; this.message = m; this.path = p;
        // Generamos el timestamp en el momento de construir el error.
        this.timestamp = LocalDateTime.now(); this.detalles = d;
    }

    // Solo getters (no setters): el ApiError es inmutable una vez creado.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
