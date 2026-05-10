package cl.duoc.vientosur.generadores.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * MODELO + ENTIDAD JPA - Generador
 *
 * Representa un generador electrico (aerogenerador, panel fotovoltaico,
 * minicentral hidraulica) y se mapea a la tabla `generadores` en PostgreSQL
 * (InsForge cloud) — patron visto en clase EA2 Clase-1 (DB Online).
 *
 * RELACION CON OTRAS ENTIDADES:
 *  - plantaId apunta a una Planta del ms-plantas (mismo PostgreSQL pero
 *    distinta tabla). NO declaramos @ManyToOne porque cada microservicio
 *    administra sus propias tablas: el "vinculo" se resuelve a nivel de
 *    aplicacion (ms-generadores le pregunta a ms-plantas si la planta
 *    existe via WebClient).
 *
 * ESTADOS: OPERATIVO | EN_MANTENCION | FUERA_DE_SERVICIO | INCOMUNICACION.
 * TIPOS:   AEROGENERADOR | PANEL_FOTOVOLTAICO | MINICENTRAL_HIDRO.
 */
@Entity
@Table(name = "generadores")
public class Generador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 30, unique = true)
    private String codigo;

    @Column(name = "planta_id", nullable = false)
    private Long plantaId;

    @Column(name = "tipo", nullable = false, length = 30)
    private String tipo;

    @Column(name = "modelo", nullable = false, length = 100)
    private String modelo;

    @Column(name = "capacidad_mw", nullable = false)
    private Double capacidadMw;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "fecha_instalacion", length = 20)
    private String fechaInstalacion;

    // Constructor sin argumentos OBLIGATORIO en JPA (Hibernate lo usa para
    // crear instancias por reflexion al traer filas de la BD).
    public Generador() {}

    public Generador(Long id, String codigo, Long plantaId, String tipo, String modelo,
                     Double capacidadMw, String estado, String fechaInstalacion) {
        this.id = id;
        this.codigo = codigo;
        this.plantaId = plantaId;
        this.tipo = tipo;
        this.modelo = modelo;
        this.capacidadMw = capacidadMw;
        this.estado = estado;
        this.fechaInstalacion = fechaInstalacion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Long getPlantaId() { return plantaId; }
    public void setPlantaId(Long plantaId) { this.plantaId = plantaId; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Double getCapacidadMw() { return capacidadMw; }
    public void setCapacidadMw(Double capacidadMw) { this.capacidadMw = capacidadMw; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getFechaInstalacion() { return fechaInstalacion; }
    public void setFechaInstalacion(String fechaInstalacion) { this.fechaInstalacion = fechaInstalacion; }
}
