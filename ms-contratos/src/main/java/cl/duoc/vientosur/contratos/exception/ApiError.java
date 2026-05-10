package cl.duoc.vientosur.contratos.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO DE ERROR - ApiError
 *
 * Es el "cuerpo estandar" de las respuestas de error que devuelve el MS.
 * Cuando algo falla, el GlobalExceptionHandler arma un ApiError y lo serializa
 * como JSON en la respuesta HTTP. Asi el cliente (Postman, frontend,
 * ms-facturacion) recibe SIEMPRE un error con la misma estructura, lo que
 * facilita parsearlo y mostrarlo al usuario.
 *
 * EJEMPLO DE RESPUESTA JSON ANTE UN 422 (R4 violada):
 * {
 *   "status": 422,
 *   "error": "Unprocessable Entity",
 *   "message": "R4 violada: el consumo 200.0 supera el saldo disponible 150.0 MWh del contrato PPA-1001",
 *   "path": "/api/v1/contratos/1/consumo",
 *   "timestamp": "2026-05-05T10:15:30",
 *   "detalles": null
 * }
 *
 * CAMPOS:
 *  - status: codigo HTTP numerico (400, 404, 422, 500).
 *  - error: nombre del codigo (ej: "Not Found").
 *  - message: descripcion legible para el usuario.
 *  - path: URI de la peticion que fallo (util para debug).
 *  - timestamp: cuando ocurrio (server-side).
 *  - detalles: lista opcional de mensajes detallados (uno por campo invalido).
 */
public class ApiError {
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private List<String> detalles;

    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        // El timestamp se fija al instante en que se construye el error.
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }

    // Getters - Jackson los usa para serializar el objeto a JSON.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
