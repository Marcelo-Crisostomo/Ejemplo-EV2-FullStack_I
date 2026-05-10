package cl.duoc.vientosur.inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * MODELO + ENTIDAD JPA - Componente
 *
 * Representa un repuesto en stock (aspa, inversor, sensor, rodete, etc.).
 * Mapeada a la tabla `componentes` en H2 file-based.
 *
 * NOTA: el SKU (codigo) se marca como unique para que la BD impida
 * duplicados a nivel de constraint, ademas de la validacion en el Service.
 */
@Entity
@Table(name = "componentes")
public class Componente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 50, unique = true)
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name = "planta_id", nullable = false)
    private Long plantaId;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(name = "proveedor", nullable = false, length = 100)
    private String proveedor;

    @Column(name = "precio_clp", nullable = false)
    private Double precioCLP;

    public Componente() {}

    public Componente(Long id, String codigo, String descripcion, Long plantaId,
                      Integer stock, Integer stockMinimo, String proveedor, Double precioCLP) {
        this.id = id; this.codigo = codigo; this.descripcion = descripcion;
        this.plantaId = plantaId; this.stock = stock; this.stockMinimo = stockMinimo;
        this.proveedor = proveedor; this.precioCLP = precioCLP;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; } public void setCodigo(String c) { this.codigo = c; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String d) { this.descripcion = d; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public Integer getStock() { return stock; } public void setStock(Integer s) { this.stock = s; }
    public Integer getStockMinimo() { return stockMinimo; } public void setStockMinimo(Integer s) { this.stockMinimo = s; }
    public String getProveedor() { return proveedor; } public void setProveedor(String p) { this.proveedor = p; }
    public Double getPrecioCLP() { return precioCLP; } public void setPrecioCLP(Double p) { this.precioCLP = p; }
}
