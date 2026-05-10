package cl.duoc.vientosur.inyeccion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * MODELO + ENTIDAD JPA - Inyeccion
 *
 * Una inyeccion al CEN: en una fecha y periodo dados, una planta inyecto
 * X MWh al sistema interconectado a traves de uno de sus generadores.
 * Mapeada a la tabla `inyecciones` en H2 file-based.
 *
 * @PrePersist asegura que el estadoReporte arranque como "PENDIENTE".
 */
@Entity
@Table(name = "inyecciones")
public class Inyeccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generador_id", nullable = false)
    private Long generadorId;

    @Column(name = "planta_id", nullable = false)
    private Long plantaId;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "periodo", nullable = false, length = 7)
    private String periodo;

    @Column(name = "mwh_inyectados", nullable = false)
    private Double mwhInyectados;

    @Column(name = "estado_reporte", nullable = false, length = 20)
    private String estadoReporte;

    public Inyeccion() {}

    public Inyeccion(Long id, Long generadorId, Long plantaId, LocalDate fecha,
                     String periodo, Double mwhInyectados, String estadoReporte) {
        this.id = id; this.generadorId = generadorId; this.plantaId = plantaId;
        this.fecha = fecha; this.periodo = periodo; this.mwhInyectados = mwhInyectados;
        this.estadoReporte = estadoReporte;
    }

    /** Inicializa el estado a PENDIENTE si el Service no lo seteo. */
    @PrePersist
    public void onPrePersist() {
        if (estadoReporte == null) estadoReporte = "PENDIENTE";
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getGeneradorId() { return generadorId; } public void setGeneradorId(Long g) { this.generadorId = g; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public LocalDate getFecha() { return fecha; } public void setFecha(LocalDate f) { this.fecha = f; }
    public String getPeriodo() { return periodo; } public void setPeriodo(String p) { this.periodo = p; }
    public Double getMwhInyectados() { return mwhInyectados; } public void setMwhInyectados(Double m) { this.mwhInyectados = m; }
    public String getEstadoReporte() { return estadoReporte; } public void setEstadoReporte(String e) { this.estadoReporte = e; }
}
