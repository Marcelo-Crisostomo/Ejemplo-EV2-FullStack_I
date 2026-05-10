package cl.duoc.vientosur.facturacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * MODELO + ENTIDAD JPA - Factura
 *
 * Documento contable emitido contra un contrato PPA.
 * Mapeada a la tabla `facturas` en H2 file-based.
 *
 * Algunos datos del contrato (numeroContrato, clienteNombre, precioMwh) se
 * DENORMALIZAN al emitir: una factura es inmutable, debe seguir teniendo
 * sentido aunque el contrato cambie despues.
 */
@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "folio", nullable = false, length = 30, unique = true)
    private String folio;

    @Column(name = "contrato_id", nullable = false)
    private Long contratoId;

    @Column(name = "numero_contrato", nullable = false, length = 30)
    private String numeroContrato;

    @Column(name = "cliente_nombre", nullable = false, length = 150)
    private String clienteNombre;

    @Column(name = "periodo", nullable = false, length = 7)
    private String periodo;

    @Column(name = "mwh_facturados", nullable = false)
    private Double mwhFacturados;

    @Column(name = "precio_mwh", nullable = false)
    private Double precioMwh;

    @Column(name = "subtotal", nullable = false)
    private Double subtotal;

    @Column(name = "iva", nullable = false)
    private Double iva;

    @Column(name = "total", nullable = false)
    private Double total;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    public Factura() {}

    public Factura(Long id, String folio, Long contratoId, String numeroContrato, String clienteNombre,
                   String periodo, Double mwhFacturados, Double precioMwh, Double subtotal,
                   Double iva, Double total, LocalDate fechaEmision, String estado) {
        this.id = id; this.folio = folio; this.contratoId = contratoId; this.numeroContrato = numeroContrato;
        this.clienteNombre = clienteNombre; this.periodo = periodo; this.mwhFacturados = mwhFacturados;
        this.precioMwh = precioMwh; this.subtotal = subtotal; this.iva = iva; this.total = total;
        this.fechaEmision = fechaEmision; this.estado = estado;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getFolio() { return folio; } public void setFolio(String f) { this.folio = f; }
    public Long getContratoId() { return contratoId; } public void setContratoId(Long c) { this.contratoId = c; }
    public String getNumeroContrato() { return numeroContrato; } public void setNumeroContrato(String n) { this.numeroContrato = n; }
    public String getClienteNombre() { return clienteNombre; } public void setClienteNombre(String c) { this.clienteNombre = c; }
    public String getPeriodo() { return periodo; } public void setPeriodo(String p) { this.periodo = p; }
    public Double getMwhFacturados() { return mwhFacturados; } public void setMwhFacturados(Double m) { this.mwhFacturados = m; }
    public Double getPrecioMwh() { return precioMwh; } public void setPrecioMwh(Double p) { this.precioMwh = p; }
    public Double getSubtotal() { return subtotal; } public void setSubtotal(Double s) { this.subtotal = s; }
    public Double getIva() { return iva; } public void setIva(Double i) { this.iva = i; }
    public Double getTotal() { return total; } public void setTotal(Double t) { this.total = t; }
    public LocalDate getFechaEmision() { return fechaEmision; } public void setFechaEmision(LocalDate f) { this.fechaEmision = f; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
