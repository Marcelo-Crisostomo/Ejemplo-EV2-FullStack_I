package cl.duoc.vientosur.telemetria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * MODELO + ENTIDAD JPA - Lectura
 *
 * Representa una lectura de telemetria de un generador (cada 15 minutos).
 * Se guarda en H2 in-memory porque son datos efimeros de alta frecuencia
 * que no necesitan persistir entre arranques (en produccion iria a una BD
 * de series de tiempo como InfluxDB o TimescaleDB).
 *
 * R1: cada generador debe enviar una lectura cada 15 minutos. El Service
 * usa findByGeneradorIdAndTimestampBetween para verificar continuidad.
 */
@Entity
@Table(name = "lecturas")
public class Lectura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generador_id", nullable = false)
    private Long generadorId;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "potencia_mw", nullable = false)
    private Double potenciaMw;

    @Column(name = "voltaje", nullable = false)
    private Double voltaje;

    @Column(name = "corriente", nullable = false)
    private Double corriente;

    @Column(name = "frecuencia_hz", nullable = false)
    private Double frecuenciaHz;

    @Column(name = "estado_sensor", nullable = false, length = 20)
    private String estadoSensor;

    public Lectura() {}

    public Lectura(Long id, Long generadorId, LocalDateTime timestamp, Double potenciaMw,
                   Double voltaje, Double corriente, Double frecuenciaHz, String estadoSensor) {
        this.id = id;
        this.generadorId = generadorId;
        this.timestamp = timestamp;
        this.potenciaMw = potenciaMw;
        this.voltaje = voltaje;
        this.corriente = corriente;
        this.frecuenciaHz = frecuenciaHz;
        this.estadoSensor = estadoSensor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGeneradorId() { return generadorId; }
    public void setGeneradorId(Long g) { this.generadorId = g; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime t) { this.timestamp = t; }
    public Double getPotenciaMw() { return potenciaMw; }
    public void setPotenciaMw(Double p) { this.potenciaMw = p; }
    public Double getVoltaje() { return voltaje; }
    public void setVoltaje(Double v) { this.voltaje = v; }
    public Double getCorriente() { return corriente; }
    public void setCorriente(Double c) { this.corriente = c; }
    public Double getFrecuenciaHz() { return frecuenciaHz; }
    public void setFrecuenciaHz(Double f) { this.frecuenciaHz = f; }
    public String getEstadoSensor() { return estadoSensor; }
    public void setEstadoSensor(String e) { this.estadoSensor = e; }
}
