package cl.duoc.vientosur.tecnicos.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.List;

/**
 * MODELO + ENTIDAD JPA - Tecnico
 *
 * Mapeada a la tabla `tecnicos` en MySQL local.
 *
 * CAMPO certificacionesTipoPlanta (List<String>):
 *  - Es una coleccion simple de strings (EOLICA / FOTOVOLTAICA / HIDROELECTRICA).
 *  - Se mapea con @ElementCollection a una tabla auxiliar `tecnico_certificaciones`
 *    (un tecnico puede tener varias filas, una por certificacion).
 *  - FetchType.EAGER porque siempre la usamos al validar R5 (no tiene
 *    sentido hacer N+1 queries).
 *
 * R5: tres campos clave deciden la elegibilidad:
 *  - certificacionesTipoPlanta (incluye el tipo solicitado).
 *  - fechaExpiracionCertificacion (>= hoy).
 *  - estado (DISPONIBLE o EN_TURNO).
 */
@Entity
@Table(name = "tecnicos")
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rut", nullable = false, length = 12, unique = true)
    private String rut;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 80)
    private String apellido;

    @Column(name = "especialidad", nullable = false, length = 30)
    private String especialidad;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tecnico_certificaciones",
                     joinColumns = @JoinColumn(name = "tecnico_id"))
    @Column(name = "tipo_planta", length = 30)
    private List<String> certificacionesTipoPlanta;

    @Column(name = "fecha_expiracion_certificacion")
    private LocalDate fechaExpiracionCertificacion;

    @Column(name = "planta_asignada_id")
    private Long plantaAsignadaId;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    public Tecnico() {}

    public Tecnico(Long id, String rut, String nombre, String apellido, String especialidad,
                   List<String> certificacionesTipoPlanta, LocalDate fechaExpiracionCertificacion,
                   Long plantaAsignadaId, String estado) {
        this.id = id; this.rut = rut; this.nombre = nombre; this.apellido = apellido;
        this.especialidad = especialidad;
        this.certificacionesTipoPlanta = certificacionesTipoPlanta;
        this.fechaExpiracionCertificacion = fechaExpiracionCertificacion;
        this.plantaAsignadaId = plantaAsignadaId;
        this.estado = estado;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getRut() { return rut; } public void setRut(String r) { this.rut = r; }
    public String getNombre() { return nombre; } public void setNombre(String n) { this.nombre = n; }
    public String getApellido() { return apellido; } public void setApellido(String a) { this.apellido = a; }
    public String getEspecialidad() { return especialidad; } public void setEspecialidad(String e) { this.especialidad = e; }
    public List<String> getCertificacionesTipoPlanta() { return certificacionesTipoPlanta; }
    public void setCertificacionesTipoPlanta(List<String> c) { this.certificacionesTipoPlanta = c; }
    public LocalDate getFechaExpiracionCertificacion() { return fechaExpiracionCertificacion; }
    public void setFechaExpiracionCertificacion(LocalDate f) { this.fechaExpiracionCertificacion = f; }
    public Long getPlantaAsignadaId() { return plantaAsignadaId; }
    public void setPlantaAsignadaId(Long p) { this.plantaAsignadaId = p; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
