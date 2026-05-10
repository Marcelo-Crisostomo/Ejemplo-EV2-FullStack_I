package cl.duoc.vientosur.reportes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * MODELO + ENTIDAD JPA - Reporte
 *
 * Representa un reporte regulatorio CONSOLIDADO. Es el resultado de combinar
 * informacion proveniente de varios microservicios (telemetria + inyeccion +
 * contratos) en un unico documento que se persiste para auditoria.
 *
 * MAPEADA A LA TABLA `reportes` EN H2 FILE-BASED:
 *  - Hibernate crea la tabla automaticamente con ddl-auto=update.
 *  - Los reportes generados sobreviven al reinicio del MS (archivo
 *    ./data/reportesdb.mv.db).
 *
 * CAMPOS:
 *  - id              : identificador interno autogenerado por la BD.
 *  - tipo            : CEN, SEC o GERENCIAL (a quien va dirigido el reporte).
 *  - periodo         : mes/ano del reporte en formato YYYY-MM (ej: 2026-04).
 *  - plantaId        : planta sobre la cual se construye el reporte.
 *  - fechaGeneracion : timestamp del instante en que se genero. Sirve para
 *                       saber "cuando vimos los datos" (los MS pueden cambiar).
 *  - contenido       : Map<String,Object> con los datos consolidados que vienen
 *                       de los 3 MS. Se persiste como JSON (CLOB) mediante el
 *                       MapToJsonConverter.
 *
 * POR QUE Map Y NO CAMPOS FIJOS:
 *  - Cada tipo de reporte (CEN/SEC/GERENCIAL) puede requerir distintos KPIs.
 *  - Usar un Map evita tener que crear una clase por tipo (KISS).
 *  - En produccion conviene tipar mas fuerte (subclases o JsonNode) para
 *    obtener validacion estatica.
 *
 * DIFERENCIA CON DTO:
 *  - El Reporte (model) es la entidad que el repositorio guarda y devuelve.
 *  - El ReporteRequestDto es lo que el cliente envia para PEDIR un reporte.
 *  - Aqui no separamos "ResponseDto" porque el modelo ya es directamente
 *    serializable a JSON sin exponer informacion sensible.
 */
@Entity
@Table(name = "reportes")
public class Reporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String tipo;                      // CEN, SEC o GERENCIAL.

    @Column(nullable = false, length = 10)
    private String periodo;                   // formato YYYY-MM.

    @Column(name = "planta_id", nullable = false)
    private Long plantaId;                    // planta a la que pertenece.

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;    // timestamp de creacion.

    // Map serializado a JSON via MapToJsonConverter. @Lob => CLOB en H2,
    // suficiente para reportes con varios KB de detalle.
    @Lob
    @Convert(converter = MapToJsonConverter.class)
    @Column(name = "contenido", columnDefinition = "CLOB")
    private Map<String, Object> contenido;    // datos agregados de los 3 MS.

    // Constructor vacio: requerido por JPA (Hibernate lo usa para hidratar
    // la entidad al leer de la BD) y por Jackson para deserializar JSON.
    public Reporte() {}

    // Constructor completo: usado por el ReporteService al construir un
    // reporte ya consolidado desde los datos de los 3 microservicios.
    public Reporte(Long id, String tipo, String periodo, Long plantaId,
                   LocalDateTime fechaGeneracion, Map<String, Object> contenido) {
        this.id = id; this.tipo = tipo; this.periodo = periodo; this.plantaId = plantaId;
        this.fechaGeneracion = fechaGeneracion; this.contenido = contenido;
    }

    // Getters y setters: necesarios para que Jackson serialice/deserialice
    // este objeto a/desde JSON cuando viaja por HTTP, y para que Hibernate
    // acceda a los campos al persistir.
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTipo() { return tipo; } public void setTipo(String t) { this.tipo = t; }
    public String getPeriodo() { return periodo; } public void setPeriodo(String p) { this.periodo = p; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; } public void setFechaGeneracion(LocalDateTime f) { this.fechaGeneracion = f; }
    public Map<String, Object> getContenido() { return contenido; } public void setContenido(Map<String, Object> c) { this.contenido = c; }
}
