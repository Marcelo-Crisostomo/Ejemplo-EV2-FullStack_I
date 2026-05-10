package cl.duoc.vientosur.telemetria.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) - LecturaDto
 *
 * Es el objeto que viaja como JSON entre el cliente (Postman, frontend,
 * o un script SCADA del generador) y el controlador. NO se persiste:
 * es solo el "pasajero" del mensaje HTTP.
 *
 * POR QUE NO ENVIAR DIRECTAMENTE EL MODEL Lectura:
 *  1. Seguridad: el cliente no debe poder enviar el id (lo asigna el server).
 *  2. Validacion: aqui declaramos las reglas de formato que protegen al
 *     sistema de datos invalidos. El modelo queda limpio.
 *  3. Versionado: si manana cambiamos el modelo interno, este DTO puede
 *     mantener su forma para no romper a clientes existentes.
 *
 * VALIDACIONES CON BEAN VALIDATION (JSR-380):
 *  Cuando el controlador anota el parametro con @Valid, Spring revisa
 *  cada campo con sus anotaciones. Si alguna falla, lanza
 *  MethodArgumentNotValidException -> 400 Bad Request via
 *  GlobalExceptionHandler.
 *
 * RANGOS ELEGIDOS POR DOMINIO:
 *  - potenciaMw: 0 a 1000 MW (cubre desde minigeneradores a parques grandes).
 *  - voltaje: positivo (no tiene sentido voltaje 0 o negativo).
 *  - corriente: cero o positivo (puede haber lecturas con 0A si el
 *    generador esta en standby).
 *  - frecuenciaHz: 45 a 65 Hz. La frecuencia nominal en Chile es 50 Hz;
 *    fuera de esa banda hay un problema serio en la red.
 */
public class LecturaDto {

    // Id del generador que envia la lectura. Obligatorio y positivo.
    @NotNull(message = "El generador es obligatorio")
    @Positive
    private Long generadorId;

    // Momento exacto de la lectura. @JsonFormat fija el formato esperado
    // del JSON: "2025-05-05T10:00:00". Sin esto, Jackson podria fallar
    // al parsear ciertas variantes de fecha.
    @NotNull(message = "El timestamp es obligatorio")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    // Potencia: rango [0, 1000] MW.
    @NotNull
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1000.0")
    private Double potenciaMw;

    // Voltaje: debe ser positivo (no cero, no negativo).
    @NotNull
    @Positive
    private Double voltaje;

    // Corriente: cero o positivo (un generador en standby puede dar 0 A).
    @NotNull
    @PositiveOrZero
    private Double corriente;

    // Frecuencia de red: nominalmente 50 Hz en Chile, banda aceptable [45, 65].
    @NotNull
    @DecimalMin(value = "45.0")
    @DecimalMax(value = "65.0")
    private Double frecuenciaHz;

    // Estado del sensor. Opcional al crear; si no llega, se asume "OK".
    // @Pattern restringe el valor a 3 opciones validas (whitelist).
    @Pattern(regexp = "OK|ERROR|FALLA_SENSOR", message = "Estado invalido")
    private String estadoSensor;

    // Getters y setters: Jackson los necesita para serializar/deserializar.
    public Long getGeneradorId() { return generadorId; }
    public void setGeneradorId(Long generadorId) { this.generadorId = generadorId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public Double getPotenciaMw() { return potenciaMw; }
    public void setPotenciaMw(Double potenciaMw) { this.potenciaMw = potenciaMw; }
    public Double getVoltaje() { return voltaje; }
    public void setVoltaje(Double voltaje) { this.voltaje = voltaje; }
    public Double getCorriente() { return corriente; }
    public void setCorriente(Double corriente) { this.corriente = corriente; }
    public Double getFrecuenciaHz() { return frecuenciaHz; }
    public void setFrecuenciaHz(Double frecuenciaHz) { this.frecuenciaHz = frecuenciaHz; }
    public String getEstadoSensor() { return estadoSensor; }
    public void setEstadoSensor(String estadoSensor) { this.estadoSensor = estadoSensor; }
}
