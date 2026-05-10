package cl.duoc.vientosur.alertas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) - AlertaDto
 *
 * Objeto que viaja en el body del request POST/PUT cuando un cliente
 * (Postman, otro MS, frontend) crea o actualiza una alerta.
 *
 * POR QUE EXISTE UN DTO SEPARADO DEL MODEL:
 *  - El cliente NO debe poder enviar id, fechaCreacion, fechaCierre ni
 *    estado: esos los asigna el sistema.
 *  - Solo expone los 4 campos editables y agrupa todas las validaciones.
 *
 * USO EN EL CONTROLLER:
 *      @PostMapping
 *      public ResponseEntity<Alerta> crear(@Valid @RequestBody AlertaDto dto)
 *  La anotacion @Valid dispara las validaciones de Bean Validation.
 *  Si alguna falla, Spring lanza MethodArgumentNotValidException que el
 *  GlobalExceptionHandler traduce a HTTP 400 con detalles por campo.
 *
 * ANOTACIONES DE VALIDACION:
 *  - @NotNull / @Positive: el id de generador debe venir y ser > 0.
 *  - @NotBlank: string requerido y no vacio.
 *  - @Pattern: lista cerrada de valores permitidos (enum-like).
 *  - @Size(max): limita longitud para evitar payloads gigantes.
 */
public class AlertaDto {

    // Identifica al generador afectado. Es referencia logica a un id que
    // vive en otro MS (ms-generadores). No usamos foreign keys entre MS.
    @NotNull @Positive
    private Long generadorId;

    // Restringe el tipo a un conjunto cerrado. Si el cliente envia
    // "INCENDIO", se rechaza con 400. Esto evita basura en la BD y permite
    // que el frontend filtre por tipos conocidos.
    @NotBlank
    @Pattern(regexp = "DATOS_FALTANTES|UMBRAL_EXCEDIDO|FALLA_SENSOR|VOLTAJE_BAJO|TEMPERATURA_ALTA",
            message = "Tipo invalido")
    private String tipo;

    // Descripcion legible del evento. Limitamos a 250 chars para que
    // entre comoda en logs, dashboards y mensajes de notificacion.
    @NotBlank @Size(max = 250)
    private String descripcion;

    // Severidad: define cuan urgente es atender la alerta. CRITICA podria,
    // por ejemplo, disparar una notificacion al jefe de turno.
    @NotBlank
    @Pattern(regexp = "BAJA|MEDIA|ALTA|CRITICA", message = "Severidad invalida")
    private String severidad;

    // Getters y setters - obligatorios para que Jackson convierta entre
    // JSON entrante y este objeto Java.
    public Long getGeneradorId() { return generadorId; }
    public void setGeneradorId(Long g) { this.generadorId = g; }
    public String getTipo() { return tipo; }
    public void setTipo(String t) { this.tipo = t; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String d) { this.descripcion = d; }
    public String getSeveridad() { return severidad; }
    public void setSeveridad(String s) { this.severidad = s; }
}
