package cl.duoc.vientosur.contratos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * MODELO + ENTIDAD JPA - Contrato
 *
 * Contrato PPA (Power Purchase Agreement) firmado con un cliente.
 * Mapeada a la tabla `contratos` en H2 file-based.
 *
 * R4 - "no superar el contrato PPA":
 *  - energiaComprometidaMwhMensual: tope mensual contractual.
 *  - energiaConsumidaMwhPeriodo: contador acumulado del periodo en curso.
 *  - saldo = comprometidoMensual - consumidoPeriodo.
 *  - El @PrePersist garantiza que el contador empiece en 0.0 si el Service
 *    olvida inicializarlo.
 */
@Entity
@Table(name = "contratos")
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_contrato", nullable = false, length = 30, unique = true)
    private String numeroContrato;

    @Column(name = "cliente_rut", nullable = false, length = 12)
    private String clienteRut;

    @Column(name = "cliente_nombre", nullable = false, length = 150)
    private String clienteNombre;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "precio_mwh", nullable = false)
    private Double precioMwh;

    @Column(name = "energia_comprometida_mwh_mensual", nullable = false)
    private Double energiaComprometidaMwhMensual;

    @Column(name = "energia_consumida_mwh_periodo", nullable = false)
    private Double energiaConsumidaMwhPeriodo;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    public Contrato() {}

    public Contrato(Long id, String numeroContrato, String clienteRut, String clienteNombre,
                    LocalDate fechaInicio, LocalDate fechaFin, Double precioMwh,
                    Double energiaComprometidaMwhMensual, Double energiaConsumidaMwhPeriodo, String estado) {
        this.id = id; this.numeroContrato = numeroContrato; this.clienteRut = clienteRut;
        this.clienteNombre = clienteNombre; this.fechaInicio = fechaInicio; this.fechaFin = fechaFin;
        this.precioMwh = precioMwh;
        this.energiaComprometidaMwhMensual = energiaComprometidaMwhMensual;
        this.energiaConsumidaMwhPeriodo = energiaConsumidaMwhPeriodo;
        this.estado = estado;
    }

    /** Inicializa el contador de consumo en 0.0 si el Service no lo sete. */
    @PrePersist
    public void onPrePersist() {
        if (energiaConsumidaMwhPeriodo == null) energiaConsumidaMwhPeriodo = 0.0;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getNumeroContrato() { return numeroContrato; } public void setNumeroContrato(String n) { this.numeroContrato = n; }
    public String getClienteRut() { return clienteRut; } public void setClienteRut(String c) { this.clienteRut = c; }
    public String getClienteNombre() { return clienteNombre; } public void setClienteNombre(String c) { this.clienteNombre = c; }
    public LocalDate getFechaInicio() { return fechaInicio; } public void setFechaInicio(LocalDate f) { this.fechaInicio = f; }
    public LocalDate getFechaFin() { return fechaFin; } public void setFechaFin(LocalDate f) { this.fechaFin = f; }
    public Double getPrecioMwh() { return precioMwh; } public void setPrecioMwh(Double p) { this.precioMwh = p; }
    public Double getEnergiaComprometidaMwhMensual() { return energiaComprometidaMwhMensual; }
    public void setEnergiaComprometidaMwhMensual(Double e) { this.energiaComprometidaMwhMensual = e; }
    public Double getEnergiaConsumidaMwhPeriodo() { return energiaConsumidaMwhPeriodo; }
    public void setEnergiaConsumidaMwhPeriodo(Double e) { this.energiaConsumidaMwhPeriodo = e; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
