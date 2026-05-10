package cl.duoc.vientosur.mantencion.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) - OrdenMantencionDto
 *
 * QUE ES UN DTO:
 *  - Es un objeto que viaja entre el cliente (Postman/frontend) y el
 *    controlador. NO es la entidad real (esa es OrdenMantencion); es
 *    solo el "contrato de entrada" para crear/actualizar ordenes.
 *  - Lleva las anotaciones de Bean Validation (JSR-380) que protegen
 *    al MS contra datos invalidos antes de que llegue al Service.
 *
 * POR QUE NO ENVIAMOS DIRECTAMENTE LA ENTIDAD OrdenMantencion:
 *  1. SEGURIDAD: el cliente no puede manipular el id, fechaInicio,
 *     fechaCierre ni el estado (campos que controla solo el sistema).
 *  2. VALIDACION CONCENTRADA: las @NotBlank, @Pattern, @FutureOrPresent
 *     viven aqui sin contaminar el modelo.
 *  3. EVOLUCION: si manana cambia la estructura interna de la orden,
 *     el contrato HTTP no se rompe.
 *
 * COMO LO USA EL CONTROLADOR:
 *      @PostMapping
 *      public ResponseEntity<...> crear(@Valid @RequestBody OrdenMantencionDto dto) {...}
 *  La anotacion @Valid dispara las validaciones declaradas aqui. Si
 *  alguna falla, Spring lanza MethodArgumentNotValidException y el
 *  GlobalExceptionHandler la traduce a HTTP 400 con detalles por campo.
 *
 * CAMPOS Y SUS REGLAS DE VALIDACION:
 *  - generadorId / plantaId / tecnicoId : @NotNull + @Positive (deben
 *    ser referencias logicas validas a los IDs de los otros MS).
 *  - tipoPlanta : restringido a EOLICA, FOTOVOLTAICA o HIDROELECTRICA
 *    (necesario para R5 al validar la certificacion del tecnico).
 *  - tipoMantencion : restringido a PREVENTIVA o CORRECTIVA (CORRECTIVA
 *    dispara R3 - reserva de stock).
 *  - codigoComponenteRequerido / cantidadComponente : son OPCIONALES
 *    aqui (sin @NotNull) porque solo se exigen si tipoMantencion es
 *    CORRECTIVA. Esa validacion condicional la hace el Service en R3.
 *  - fechaProgramada : debe ser hoy o futura (@FutureOrPresent), nunca
 *    en el pasado.
 */
public class OrdenMantencionDto {

    // Generador sobre el cual se hara la mantencion. R2 lo bloqueara.
    @NotNull @Positive
    private Long generadorId;

    // Planta a la que pertenece el generador. Contexto para reportes.
    @NotNull @Positive
    private Long plantaId;

    // Tipo de planta - se envia al ms-tecnicos para verificar elegibilidad (R5).
    @NotBlank
    @Pattern(regexp = "EOLICA|FOTOVOLTAICA|HIDROELECTRICA")
    private String tipoPlanta;

    // PREVENTIVA = mantencion programada de rutina, no requiere repuesto.
    // CORRECTIVA = reparacion por falla, dispara R3 (reserva de stock).
    @NotBlank
    @Pattern(regexp = "PREVENTIVA|CORRECTIVA")
    private String tipoMantencion;

    // Descripcion textual del trabajo (max 250 caracteres para evitar abusos).
    @NotBlank @Size(max = 250)
    private String descripcion;

    // Tecnico asignado - validado contra ms-tecnicos en R5.
    @NotNull @Positive
    private Long tecnicoId;

    // Codigo del repuesto - obligatorio solo cuando es CORRECTIVA (lo
    // valida el Service, no las anotaciones, porque es condicional).
    private String codigoComponenteRequerido;

    // Cantidad del repuesto - permite cero/positivo. La validacion de
    // disponibilidad real la hace ms-inventario via WebClient.
    @PositiveOrZero
    private Integer cantidadComponente;

    // Fecha en que se planifica realizar la mantencion. @JsonFormat
    // garantiza que Jackson interprete el string ISO-8601 correctamente.
    // @FutureOrPresent rechaza fechas pasadas: no tiene sentido programar
    // mantencion en el pasado.
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @FutureOrPresent
    private LocalDateTime fechaProgramada;

    // Getters y setters - obligatorios para que Jackson deserialice el
    // JSON entrante a este objeto y para que el Service lea sus campos.
    public Long getGeneradorId() { return generadorId; } public void setGeneradorId(Long g) { this.generadorId = g; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public String getTipoPlanta() { return tipoPlanta; } public void setTipoPlanta(String t) { this.tipoPlanta = t; }
    public String getTipoMantencion() { return tipoMantencion; } public void setTipoMantencion(String t) { this.tipoMantencion = t; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String d) { this.descripcion = d; }
    public Long getTecnicoId() { return tecnicoId; } public void setTecnicoId(Long t) { this.tecnicoId = t; }
    public String getCodigoComponenteRequerido() { return codigoComponenteRequerido; }
    public void setCodigoComponenteRequerido(String c) { this.codigoComponenteRequerido = c; }
    public Integer getCantidadComponente() { return cantidadComponente; }
    public void setCantidadComponente(Integer c) { this.cantidadComponente = c; }
    public LocalDateTime getFechaProgramada() { return fechaProgramada; } public void setFechaProgramada(LocalDateTime f) { this.fechaProgramada = f; }
}
