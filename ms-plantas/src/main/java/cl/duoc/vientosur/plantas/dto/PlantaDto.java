package cl.duoc.vientosur.plantas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) - PlantaDto
 *
 * QUE ES UN DTO:
 *  - Es un objeto que se usa SOLO para transportar datos entre el cliente
 *    (Postman, frontend) y el controlador. No representa la entidad real.
 *  - Lleva las VALIDACIONES de Bean Validation (JSR-380) que protegen al
 *    sistema de datos invalidos.
 *
 * POR QUE SEPARAR DTO DE MODEL:
 *  1. Seguridad: el cliente no puede manipular campos internos como el id.
 *  2. Flexibilidad: el JSON de entrada puede tener distintos campos que la
 *     entidad (por ejemplo, no recibimos id ni timestamps).
 *  3. Validacion limpia: las anotaciones @NotBlank, @Pattern, etc., quedan
 *     concentradas aqui sin contaminar el modelo.
 *
 * COMO LO USA EL CONTROLADOR:
 *      @PostMapping
 *      public ResponseEntity<...> crear(@Valid @RequestBody PlantaDto dto) {...}
 *  La anotacion @Valid dispara las validaciones declaradas en este DTO.
 *  Si alguna falla, Spring lanza MethodArgumentNotValidException, que el
 *  GlobalExceptionHandler captura y transforma en un HTTP 400 con detalles.
 *
 * ANOTACIONES DE VALIDACION USADAS:
 *  - @NotBlank: el string no puede ser null, vacio o solo espacios.
 *  - @NotNull: el campo no puede ser null (sirve para tipos no-string).
 *  - @Size(min, max): longitud minima y maxima de un string.
 *  - @Pattern(regexp): obliga a cumplir una expresion regular.
 *  - @DecimalMin/@DecimalMax: rango numerico (sirve para Double/BigDecimal).
 *  - @Positive: el numero debe ser mayor que cero.
 */
public class PlantaDto {

    // El nombre debe existir y tener entre 3 y 80 caracteres.
    // Si el usuario envia "" o " ", @NotBlank lo rechaza.
    @NotBlank(message = "El nombre de la planta es obligatorio")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    private String nombre;

    // tipoFuente esta restringido a tres valores. Si llega "NUCLEAR" se
    // rechaza con 400 Bad Request gracias al @Pattern.
    @NotBlank(message = "El tipo de fuente es obligatorio")
    @Pattern(regexp = "EOLICA|FOTOVOLTAICA|HIDROELECTRICA",
            message = "Tipo de fuente debe ser EOLICA, FOTOVOLTAICA o HIDROELECTRICA")
    private String tipoFuente;

    @NotBlank(message = "La region es obligatoria")
    private String region;

    @NotBlank(message = "La comuna es obligatoria")
    private String comuna;

    // Latitud restringida al rango geografico de Chile continental.
    // Si llega un valor fuera de rango (ej: 45.0 que seria hemisferio norte),
    // se rechaza con 400.
    @NotNull(message = "La latitud es obligatoria")
    @DecimalMin(value = "-56.0") @DecimalMax(value = "-17.0")
    private Double latitud;

    @NotNull(message = "La longitud es obligatoria")
    @DecimalMin(value = "-110.0") @DecimalMax(value = "-66.0")
    private Double longitud;

    // No tiene sentido una planta de 0 MW o negativa.
    @NotNull(message = "La capacidad instalada es obligatoria")
    @Positive(message = "La capacidad debe ser positiva")
    private Double capacidadInstaladaMw;

    // El estado es opcional al crear (se asume OPERATIVA por defecto en el
    // service), pero si viene, debe ser uno de estos tres valores.
    @Pattern(regexp = "OPERATIVA|EN_MANTENCION|FUERA_DE_SERVICIO",
            message = "Estado invalido")
    private String estado;

    // Getters y setters - obligatorios para que Jackson pueda deserializar
    // el JSON entrante a este objeto.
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
    public void setCapacidadInstaladaMw(Double cap) { this.capacidadInstaladaMw = cap; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
