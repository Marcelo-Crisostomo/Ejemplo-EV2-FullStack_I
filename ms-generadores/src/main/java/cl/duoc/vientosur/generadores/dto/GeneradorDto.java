package cl.duoc.vientosur.generadores.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) - GeneradorDto
 *
 * QUE ES UN DTO:
 *  - Es un objeto que se usa SOLO para transportar datos entre el cliente
 *    (Postman, frontend) y el controlador. No representa la entidad real.
 *  - Lleva las VALIDACIONES de Bean Validation (JSR-380) que protegen al
 *    sistema de datos invalidos antes de que lleguen a la logica de negocio.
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
 *      public ResponseEntity<...> crear(@Valid @RequestBody GeneradorDto dto) {...}
 *  La anotacion @Valid dispara las validaciones declaradas en este DTO.
 *  Si alguna falla, Spring lanza MethodArgumentNotValidException, que el
 *  GlobalExceptionHandler captura y transforma en HTTP 400 con detalles.
 *
 * ANOTACIONES DE VALIDACION USADAS:
 *  - @NotBlank: el string no puede ser null, vacio o solo espacios.
 *  - @NotNull: el campo no puede ser null (sirve para tipos no-string).
 *  - @Size(min, max): longitud minima y maxima de un string.
 *  - @Pattern(regexp): obliga a cumplir una expresion regular.
 *  - @Positive: el numero debe ser mayor que cero.
 */
public class GeneradorDto {

    // Codigo legible del generador (ej. AEG-001). Obligatorio y con tope
    // razonable para evitar abuso de longitud.
    @NotBlank(message = "El codigo es obligatorio")
    @Size(min = 3, max = 30)
    private String codigo;

    // plantaId apunta a una Planta del ms-plantas. Obligatorio y debe ser
    // positivo (un id <= 0 nunca seria valido).
    // OJO: aqui solo se valida el formato. La existencia REAL de esa planta
    // se valida en el Service llamando al ms-plantas via WebClient.
    @NotNull(message = "La planta asociada es obligatoria")
    @Positive
    private Long plantaId;

    // El tipo esta restringido a tres valores. Si llega otro (ej. "BIOMASA"),
    // se rechaza con 400 Bad Request gracias al @Pattern.
    @NotBlank
    @Pattern(regexp = "AEROGENERADOR|PANEL_FOTOVOLTAICO|MINICENTRAL_HIDRO",
            message = "Tipo invalido")
    private String tipo;

    // Modelo comercial del fabricante. Obligatorio para trazabilidad/inventario.
    @NotBlank
    private String modelo;

    // No tiene sentido un generador de 0 MW o negativo.
    @NotNull
    @Positive(message = "La capacidad debe ser positiva")
    private Double capacidadMw;

    // El estado es opcional al crear (se asume OPERATIVO por defecto en el
    // service), pero si viene, debe ser uno de estos cuatro valores.
    @Pattern(regexp = "OPERATIVO|FUERA_DE_SERVICIO|EN_MANTENCION|INCOMUNICACION",
            message = "Estado invalido")
    private String estado;

    // Fecha en formato libre (ISO YYYY-MM-DD). No se valida estricto para
    // mantener simple el ejemplo academico.
    private String fechaInstalacion;

    // Getters y setters - obligatorios para que Jackson pueda deserializar
    // el JSON entrante a este objeto.
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Long getPlantaId() { return plantaId; }
    public void setPlantaId(Long plantaId) { this.plantaId = plantaId; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Double getCapacidadMw() { return capacidadMw; }
    public void setCapacidadMw(Double cap) { this.capacidadMw = cap; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getFechaInstalacion() { return fechaInstalacion; }
    public void setFechaInstalacion(String fecha) { this.fechaInstalacion = fecha; }
}
