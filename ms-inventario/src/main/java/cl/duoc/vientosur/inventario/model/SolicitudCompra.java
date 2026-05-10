package cl.duoc.vientosur.inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * MODELO + ENTIDAD JPA - SolicitudCompra
 *
 * Evento transaccional creado automaticamente por la regla R3 cuando un
 * componente tiene stock=0 y alguien intenta reservarlo. Mapeada a la
 * tabla `solicitudes_compra` en H2 file-based.
 *
 * El @PrePersist asegura que fechaSolicitud quede seteada aunque el
 * Service la omita (defensa en profundidad).
 */
@Entity
@Table(name = "solicitudes_compra")
public class SolicitudCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "componente_id", nullable = false)
    private Long componenteId;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "proveedor", nullable = false, length = 100)
    private String proveedor;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    public SolicitudCompra() {}

    public SolicitudCompra(Long id, Long componenteId, Integer cantidad, String proveedor,
                           LocalDateTime fechaSolicitud, String estado) {
        this.id = id; this.componenteId = componenteId; this.cantidad = cantidad;
        this.proveedor = proveedor; this.fechaSolicitud = fechaSolicitud; this.estado = estado;
    }

    /** Auto-completa la fechaSolicitud antes de insertar. */
    @PrePersist
    public void onPrePersist() {
        if (fechaSolicitud == null) fechaSolicitud = LocalDateTime.now();
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getComponenteId() { return componenteId; } public void setComponenteId(Long c) { this.componenteId = c; }
    public Integer getCantidad() { return cantidad; } public void setCantidad(Integer c) { this.cantidad = c; }
    public String getProveedor() { return proveedor; } public void setProveedor(String p) { this.proveedor = p; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; } public void setFechaSolicitud(LocalDateTime f) { this.fechaSolicitud = f; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
