package cl.duoc.vientosur.alertas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * MODELO + ENTIDAD JPA - Alerta
 *
 * Notificacion de un incidente sobre un generador. Se guarda en H2 en
 * memoria porque las alertas son notificaciones temporales (en produccion
 * irian a un sistema como Redis o un broker de mensajes).
 *
 * CICLO DE VIDA:
 *  1. Se crea con estado "ABIERTA" y fechaCreacion = ahora (auto via @PrePersist).
 *  2. Puede actualizarse (tipo / descripcion / severidad).
 *  3. Se cierra con PATCH /alertas/{id}/cerrar (estado "CERRADA", fechaCierre = ahora).
 *
 * @PrePersist: callback de JPA que Hibernate ejecuta JUSTO ANTES de
 *  insertar la fila. Lo usamos para auto-completar fechaCreacion si el
 *  Service no la setea, garantizando trazabilidad sin acoplar al cliente.
 */
@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generador_id", nullable = false)
    private Long generadorId;

    @Column(name = "tipo", nullable = false, length = 50)
    private String tipo;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "severidad", nullable = false, length = 20)
    private String severidad;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    public Alerta() {}

    public Alerta(Long id, Long generadorId, String tipo, String descripcion, String severidad,
                  String estado, LocalDateTime fechaCreacion, LocalDateTime fechaCierre) {
        this.id = id; this.generadorId = generadorId; this.tipo = tipo;
        this.descripcion = descripcion; this.severidad = severidad; this.estado = estado;
        this.fechaCreacion = fechaCreacion; this.fechaCierre = fechaCierre;
    }

    /** Auto-completa fechaCreacion antes de insertar (regla del repositorio). */
    @PrePersist
    public void onPrePersist() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getGeneradorId() { return generadorId; } public void setGeneradorId(Long g) { this.generadorId = g; }
    public String getTipo() { return tipo; } public void setTipo(String t) { this.tipo = t; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String d) { this.descripcion = d; }
    public String getSeveridad() { return severidad; } public void setSeveridad(String s) { this.severidad = s; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; } public void setFechaCreacion(LocalDateTime f) { this.fechaCreacion = f; }
    public LocalDateTime getFechaCierre() { return fechaCierre; } public void setFechaCierre(LocalDateTime f) { this.fechaCierre = f; }
}
