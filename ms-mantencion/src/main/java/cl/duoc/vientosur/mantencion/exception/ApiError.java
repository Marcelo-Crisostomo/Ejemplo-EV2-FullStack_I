package cl.duoc.vientosur.mantencion.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO DE RESPUESTA DE ERROR - ApiError
 *
 * Estructura JSON estandar que devuelve el MS cuando algo falla.
 * Garantiza que TODOS los errores (404, 400, 422, 500) tengan el
 * mismo formato, lo que facilita al cliente (frontend, otro MS,
 * Postman) parsearlos siempre igual.
 *
 * EJEMPLO DE RESPUESTA:
 *   {
 *     "status": 422,
 *     "error": "Unprocessable Entity",
 *     "message": "R5: el tecnico 7 no esta certificado/vigente para tipo EOLICA",
 *     "path": "/api/v1/mantenciones",
 *     "timestamp": "2026-05-05T14:33:21.123",
 *     "detalles": null
 *   }
 *
 * CAMPOS:
 *  - status     : codigo HTTP (404, 400, 422, 500).
 *  - error      : nombre estandar del error ("Not Found", etc.).
 *  - message    : mensaje legible para el desarrollador/usuario.
 *  - path       : URI que se invoco (ayuda a debuggear).
 *  - timestamp  : momento exacto del error (trazabilidad).
 *  - detalles   : lista opcional de errores especificos (Bean Validation
 *                 reporta uno por cada campo invalido aqui).
 *
 * Es un POJO simple con getters porque Jackson lo serializa
 * automaticamente al JSON de la respuesta HTTP.
 */
public class ApiError {
    private int status; private String error; private String message; private String path;
    private LocalDateTime timestamp; private List<String> detalles;

    /**
     * Constructor que setea timestamp = ahora automaticamente.
     * El llamador (GlobalExceptionHandler) solo se preocupa por los
     * datos del error; el momento se registra solo.
     */
    public ApiError(int s, String e, String m, String p, List<String> d) {
        this.status=s; this.error=e; this.message=m; this.path=p;
        this.timestamp=LocalDateTime.now(); this.detalles=d;
    }

    // Getters - Jackson los necesita para serializar a JSON.
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public List<String> getDetalles() { return detalles; }
}
