package cl.duoc.vientosur.mantencion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * MODELO + ENTIDAD JPA - OrdenMantencion
 *
 * Mapeada a la tabla `ordenes_mantencion` en MySQL local.
 *
 * CICLO DE VIDA:
 *   ACTIVA  ->  EN_EJECUCION  ->  CERRADA
 *      \-----> BLOQUEADA_POR_STOCK (terminal hasta reposicion).
 *
 * REGLAS APLICADAS:
 *  R2: orden activa -> generador FUERA_DE_SERVICIO.
 *  R3: si tipoMantencion=CORRECTIVA, exige stock del repuesto.
 *  R5: tecnico debe estar certificado y vigente para tipoPlanta.
 *
 * Las "FK" generadorId / plantaId / tecnicoId son referencias logicas a
 * otros microservicios (ms-generadores, ms-plantas, ms-tecnicos). NO se
 * declaran @ManyToOne porque cada MS administra sus propias tablas.
 */
@Entity
@Table(name = "ordenes_mantencion")
public class OrdenMantencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generador_id", nullable = false)
    private Long generadorId;

    @Column(name = "planta_id", nullable = false)
    private Long plantaId;

    @Column(name = "tipo_planta", nullable = false, length = 30)
    private String tipoPlanta;

    @Column(name = "tipo_mantencion", nullable = false, length = 30)
    private String tipoMantencion;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "tecnico_id", nullable = false)
    private Long tecnicoId;

    @Column(name = "codigo_componente_requerido", length = 50)
    private String codigoComponenteRequerido;

    @Column(name = "cantidad_componente")
    private Integer cantidadComponente;

    @Column(name = "fecha_programada")
    private LocalDateTime fechaProgramada;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    public OrdenMantencion() {}

    public OrdenMantencion(Long id, Long generadorId, Long plantaId, String tipoPlanta,
                           String tipoMantencion, String descripcion, Long tecnicoId,
                           String codigoComponenteRequerido, Integer cantidadComponente,
                           LocalDateTime fechaProgramada, LocalDateTime fechaInicio,
                           LocalDateTime fechaCierre, String estado) {
        this.id = id; this.generadorId = generadorId; this.plantaId = plantaId;
        this.tipoPlanta = tipoPlanta; this.tipoMantencion = tipoMantencion;
        this.descripcion = descripcion; this.tecnicoId = tecnicoId;
        this.codigoComponenteRequerido = codigoComponenteRequerido;
        this.cantidadComponente = cantidadComponente;
        this.fechaProgramada = fechaProgramada; this.fechaInicio = fechaInicio;
        this.fechaCierre = fechaCierre; this.estado = estado;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getGeneradorId() { return generadorId; } public void setGeneradorId(Long g) { this.generadorId = g; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public String getTipoPlanta() { return tipoPlanta; } public void setTipoPlanta(String t) { this.tipoPlanta = t; }
    public String getTipoMantencion() { return tipoMantencion; } public void setTipoMantencion(String t) { this.tipoMantencion = t; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String d) { this.descripcion = d; }
    public Long getTecnicoId() { return tecnicoId; } public void setTecnicoId(Long t) { this.tecnicoId = t; }
    public String getCodigoComponenteRequerido() { return codigoComponenteRequerido; }
    public void setCodigoComponenteRequerido(String c) { this.codigoComponenteRequerido = c; }
    public Integer getCantidadComponente() { return cantidadComponente; }
    public void setCantidadComponente(Integer c) { this.cantidadComponente = c; }
    public LocalDateTime getFechaProgramada() { return fechaProgramada; } public void setFechaProgramada(LocalDateTime f) { this.fechaProgramada = f; }
    public LocalDateTime getFechaInicio() { return fechaInicio; } public void setFechaInicio(LocalDateTime f) { this.fechaInicio = f; }
    public LocalDateTime getFechaCierre() { return fechaCierre; } public void setFechaCierre(LocalDateTime f) { this.fechaCierre = f; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
