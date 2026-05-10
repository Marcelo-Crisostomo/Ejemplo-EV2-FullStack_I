package cl.duoc.vientosur.reportes.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MODELO DE RESPUESTA DE ERROR - ApiError
 *
 * Estructura estandarizada que el MS devuelve al cliente cuando ocurre
 * un error. Tener un formato unificado facilita al frontend (o a Postman)
 * presentar mensajes consistentes.
 *
 * CAMPOS:
 *  - status    : codigo HTTP numerico (400, 404, 422, 500...).
 *  - error     : nombre canonico del codigo ("Bad Request", "Not Found"...).
 *  - message   : descripcion legible del problema (de la excepcion original).
 *  - path      : URI que provoco el error. Util para debug.
 *  - timestamp : momento exacto del error (para correlacionar con logs).
 *  - detalles  : lista opcional con errores adicionales (ej. validacion por
 *                 campo: ["tipo: no debe ser nulo", "periodo: formato invalido"]).
 *
 * EJEMPLO DE JSON RETORNADO:
 *  {
 *      "status": 400,
 *      "error": "Bad Request",
 *      "message": "Errores de validacion",
 *      "path": "/api/v1/reportes",
 *      "timestamp": "2026-04-15T10:30:00",
 *      "detalles": ["tipo: Tipo de reporte invalido"]
 *  }
 */
public class ApiError {
    private int status; private String error; private String message; private String path;
    private LocalDateTime timestamp; private List<String> detalles;

    // Constructor que rellena timestamp automaticamente con LocalDateTime.now().
    // El llamador (GlobalExceptionHandler) solo aporta los datos del error.
    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }
    // Solo getters: el ApiError es inmutable hacia afuera. Jackson lo
    // serializa a JSON al ser devuelto en un ResponseEntity<ApiError>.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
