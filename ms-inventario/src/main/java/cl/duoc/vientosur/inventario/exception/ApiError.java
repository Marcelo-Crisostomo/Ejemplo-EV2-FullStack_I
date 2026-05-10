package cl.duoc.vientosur.inventario.exception;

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
 *    "message": "Ya existe componente con codigo ASPA-V90",
 *    "path": "/api/v1/inventario",
 *    "timestamp": "2026-05-05T12:34:56",
 *    "detalles": null
 *  }
 *
 * CAMPOS:
 *  - status: codigo HTTP numerico (404, 422, 400, 500).
 *  - error: nombre del codigo HTTP (Not Found, Unprocessable Entity, etc.).
 *  - message: mensaje legible para el usuario o desarrollador.
 *  - path: URL del endpoint que fallo (util para diagnostico).
 *  - timestamp: cuando ocurrio (LocalDateTime se serializa a ISO).
 *  - detalles: lista opcional para errores de validacion campo por campo.
 *    Si no aplica, va null.
 */
public class ApiError {
    private int status; private String error; private String message; private String path;
    private LocalDateTime timestamp; private List<String> detalles;

    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        // Generamos el timestamp en el momento de construir el error.
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }

    // Solo getters: el ApiError es inmutable una vez creado.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
