package cl.duoc.vientosur.plantas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * MODELO DE DOMINIO + ENTIDAD JPA - Planta
 *
 * Esta clase representa una planta/parque de generacion electrica y a la
 * vez es una entidad JPA mapeada a la tabla `plantas` en PostgreSQL
 * (InsForge cloud) — exactamente como vimos en clase EA2 Clase-1 (DB Online).
 *
 * ANOTACIONES JPA:
 *  - @Entity: le dice a Hibernate "esta clase es una tabla en la BD".
 *  - @Table(name="plantas"): nombre exacto de la tabla en PostgreSQL.
 *  - @Id: marca el campo `id` como clave primaria.
 *  - @GeneratedValue(strategy=IDENTITY): la BD genera el id automaticamente
 *    (equivalente a SERIAL/BIGSERIAL en PostgreSQL).
 *  - @Column(name="...", nullable=false): mapea el atributo Java a una
 *    columna SQL especifica con sus restricciones.
 *
 * PATRON CSR:
 *  - Pertenece a la capa MODEL: solo atributos, constructores, getters y
 *    setters. NO contiene logica de negocio.
 *  - Las VALIDACIONES de entrada van en PlantaDto.java (no aqui), porque
 *    el modelo describe la BD, no el contrato de la API.
 *
 * TIPOS DE FUENTE: EOLICA | FOTOVOLTAICA | HIDROELECTRICA.
 * ESTADOS:         OPERATIVA | EN_MANTENCION | FUERA_DE_SERVICIO.
 */
@Entity
@Table(name = "plantas")
public class Planta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "tipo_fuente", nullable = false, length = 30)
    private String tipoFuente;

    @Column(name = "region", nullable = false, length = 80)
    private String region;

    @Column(name = "comuna", nullable = false, length = 80)
    private String comuna;

    @Column(name = "latitud", nullable = false)
    private Double latitud;

    @Column(name = "longitud", nullable = false)
    private Double longitud;

    @Column(name = "capacidad_instalada_mw", nullable = false)
    private Double capacidadInstaladaMw;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    // Constructor sin argumentos OBLIGATORIO en JPA: Hibernate lo usa para
    // crear instancias por reflexion al traer filas desde la BD.
    public Planta() {}

    // Constructor completo: util para crear instancias en tests, en el
    // DataLoader y en el Service al mapear DTOs.
    public Planta(Long id, String nombre, String tipoFuente, String region, String comuna,
                  Double latitud, Double longitud, Double capacidadInstaladaMw, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.tipoFuente = tipoFuente;
        this.region = region;
        this.comuna = comuna;
        this.latitud = latitud;
        this.longitud = longitud;
        this.capacidadInstaladaMw = capacidadInstaladaMw;
        this.estado = estado;
    }

    // Getters y setters: usados por Hibernate (lectura/escritura de columnas)
    // y por Jackson (serializacion/deserializacion de JSON).
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoFuente() { return tipoFuente; }
    public void setTipoFuente(String tipoFuente) { this.tipoFuente = tipoFuente; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public Double getCapacidadInstaladaMw() { return capacidadInstaladaMw; }
    public void setCapacidadInstaladaMw(Double capacidadInstaladaMw) { this.capacidadInstaladaMw = capacidadInstaladaMw; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
