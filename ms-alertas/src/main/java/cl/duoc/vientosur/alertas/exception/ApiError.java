package cl.duoc.vientosur.alertas.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ApiError - Modelo de respuesta de error uniforme para toda la API.
 *
 * QUE ES:
 *  - Un POJO que representa el JSON que se devuelve al cliente cuando
 *    algo falla. Lo construye el GlobalExceptionHandler a partir de la
 *    excepcion capturada.
 *
 * POR QUE TENER UN FORMATO ESTANDAR DE ERROR:
 *  - El cliente (frontend / Postman / otro MS) siempre recibe la misma
 *    estructura sin importar que tipo de error ocurrio. Asi puede manejar
 *    los errores con codigo generico.
 *  - Es buena practica REST y la rubrica del docente lo exige.
 *
 * CAMPOS DEL JSON DE ERROR:
 *  - status: codigo HTTP numerico (404, 422, 400, 500).
 *  - error: nombre del codigo HTTP ("Not Found", "Bad Request", ...).
 *  - message: mensaje principal legible para humanos.
 *  - path: la URL donde ocurrio el error (util para debugging).
 *  - timestamp: cuando ocurrio (auditoria).
 *  - detalles: lista opcional con detalles adicionales (ej. errores
 *    campo-por-campo de validacion).
 *
 * EJEMPLO DE JSON GENERADO:
 *  {
 *    "status": 422,
 *    "error": "Unprocessable Entity",
 *    "message": "La alerta 5 ya esta cerrada",
 *    "path": "/api/v1/alertas/5/cerrar",
 *    "timestamp": "2026-05-05T10:30:00",
 *    "detalles": null
 *  }
 */
public class ApiError {
    private int status; private String error; private String message; private String path;
    private LocalDateTime timestamp; private List<String> detalles;

    // Constructor que recibe todos los campos. timestamp se setea
    // automaticamente a "ahora" para que el handler no tenga que pasarlo.
    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }

    // Getters: Jackson los usa para convertir este objeto a JSON.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
