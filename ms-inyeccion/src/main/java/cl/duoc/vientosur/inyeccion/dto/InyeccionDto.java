package cl.duoc.vientosur.inyeccion.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) - InyeccionDto
 *
 * QUE ES UN DTO:
 *  - Objeto que se usa SOLO para transportar datos entre el cliente
 *    (Postman, frontend, otros MS) y el controlador.
 *  - No incluye id (lo asigna el servidor) ni estadoReporte (lo administra
 *    solo el flujo interno del MS - inicia en PENDIENTE).
 *
 * POR QUE SEPARAR DTO DE MODEL:
 *  1) Seguridad: el cliente no puede setear directamente el estadoReporte
 *     a "REPORTADO_CEN" sin pasar por el endpoint /reportar-cen.
 *  2) Validaciones (@NotNull, @Pattern, etc.) concentradas aqui.
 *  3) Estabilidad de la API publica frente a cambios internos del modelo.
 *
 * VALIDACIONES IMPORTANTES:
 *  - generadorId y plantaId: positivos (no se aceptan ids 0 o negativos).
 *  - fecha: obligatoria.
 *  - periodo: debe seguir el formato YYYY-MM (regex \\d{4}-\\d{2}).
 *  - mwhInyectados: PositiveOrZero - se permite 0 (puede haber dias sin
 *    generacion por mantenimiento), pero nunca negativo.
 *
 * COMO LO USA EL CONTROLADOR:
 *      @PostMapping
 *      public ResponseEntity<...> registrar(@Valid @RequestBody InyeccionDto dto) {...}
 *  La anotacion @Valid dispara las validaciones aqui declaradas. Si alguna
 *  falla, Spring lanza MethodArgumentNotValidException -> HTTP 400.
 */
public class InyeccionDto {

    // Id del generador que produjo la energia. Debe ser un id valido
    // (positivo); el Service luego validara via WebClient que tenga telemetria.
    @NotNull @Positive
    private Long generadorId;

    // Id de la planta a la que pertenece el generador.
    @NotNull @Positive
    private Long plantaId;

    // Fecha de la inyeccion (no se valida @PastOrPresent porque puede haber
    // registros retroactivos al cierre de mes).
    @NotNull
    private LocalDate fecha;

    // Periodo contable YYYY-MM. El regex obliga a usar 4 digitos para el ano
    // y 2 para el mes (ej: "2026-04"), evitando formatos ambiguos.
    @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "Periodo formato YYYY-MM")
    private String periodo;

    // MWh inyectados. PositiveOrZero permite registrar dias sin produccion
    // (importante para tener trazabilidad completa por dia, no solo cuando hubo generacion).
    @NotNull @PositiveOrZero
    private Double mwhInyectados;

    // Getters y setters - obligatorios para que Jackson deserialice el JSON
    // entrante y para que el service pueda leer los valores.
    public Long getGeneradorId() { return generadorId; } public void setGeneradorId(Long g) { this.generadorId = g; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public LocalDate getFecha() { return fecha; } public void setFecha(LocalDate f) { this.fecha = f; }
    public String getPeriodo() { return periodo; } public void setPeriodo(String p) { this.periodo = p; }
    public Double getMwhInyectados() { return mwhInyectados; } public void setMwhInyectados(Double m) { this.mwhInyectados = m; }
}
