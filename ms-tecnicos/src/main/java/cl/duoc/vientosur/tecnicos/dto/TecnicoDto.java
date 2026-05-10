package cl.duoc.vientosur.tecnicos.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO - TecnicoDto
 *
 * Objeto que viaja en el body del request POST/PUT cuando un cliente
 * crea o actualiza un tecnico. Encapsula las VALIDACIONES de Bean Validation
 * y oculta campos internos como id.
 *
 * VALIDACIONES UTILIZADAS:
 *  - @NotBlank, @Size: campos string obligatorios y con limites de longitud.
 *  - @Pattern: lista cerrada de valores permitidos (enum-like).
 *  - @NotEmpty: la lista debe traer al menos un elemento.
 *  - @FutureOrPresent: la fecha debe ser hoy o posterior (al CREAR).
 *  - @NotNull: campos no-string que no pueden venir nulos.
 *
 * USO EN EL CONTROLLER:
 *      @PostMapping
 *      public ResponseEntity<Tecnico> crear(@Valid @RequestBody TecnicoDto dto)
 *  El @Valid dispara las validaciones; si fallan, el handler global
 *  responde 400 Bad Request con detalles por campo.
 */
public class TecnicoDto {

    // Validacion del RUT chileno con DV (digito verificador puede ser numero o K).
    // Si el cliente envia "123-X" o "abc", se rechaza con 400.
    @NotBlank
    @Pattern(regexp = "\\d{7,8}-[\\dkK]", message = "RUT invalido. Formato: 12345678-9")
    private String rut;

    @NotBlank @Size(min = 2, max = 50)
    private String nombre;

    @NotBlank @Size(min = 2, max = 50)
    private String apellido;

    // Especialidad principal del tecnico. Restringida a un set conocido
    // para evitar valores libres que rompan filtros y reportes.
    @NotBlank
    @Pattern(regexp = "ELECTRICO|MECANICO|ELECTRONICO|HIDRAULICO|GENERAL")
    private String especialidad;

    // Lista de tipos de planta para los que esta certificado.
    // @NotEmpty -> debe tener al menos uno (regla R5: sin certificacion no
    // puede atender mantenciones).
    // El @Pattern dentro del generico valida CADA elemento de la lista.
    @NotEmpty(message = "Debe poseer al menos una certificacion")
    private List<@Pattern(regexp = "EOLICA|FOTOVOLTAICA|HIDROELECTRICA") String> certificacionesTipoPlanta;

    // @FutureOrPresent: al CREAR un tecnico, su certificacion no puede
    // estar vencida. La logica de "vigencia al momento de asignar
    // mantencion" se aplica en el service (esElegible) y depende de
    // LocalDate.now() en cada llamada.
    @NotNull
    @FutureOrPresent(message = "La certificacion debe estar vigente o futura al momento de crear")
    private LocalDate fechaExpiracionCertificacion;

    // Opcional: id de la planta donde esta asignado.
    // Si no viene, el tecnico queda sin asignacion.
    private Long plantaAsignadaId;

    // Estado opcional al crear; el service asume DISPONIBLE por defecto.
    @Pattern(regexp = "DISPONIBLE|EN_TURNO|VACACIONES|LICENCIA")
    private String estado;

    // Getters y setters - Jackson los necesita para mapear JSON <-> objeto.
    public String getRut() { return rut; } public void setRut(String r) { this.rut = r; }
    public String getNombre() { return nombre; } public void setNombre(String n) { this.nombre = n; }
    public String getApellido() { return apellido; } public void setApellido(String a) { this.apellido = a; }
    public String getEspecialidad() { return especialidad; } public void setEspecialidad(String e) { this.especialidad = e; }
    public List<String> getCertificacionesTipoPlanta() { return certificacionesTipoPlanta; }
    public void setCertificacionesTipoPlanta(List<String> c) { this.certificacionesTipoPlanta = c; }
    public LocalDate getFechaExpiracionCertificacion() { return fechaExpiracionCertificacion; }
    public void setFechaExpiracionCertificacion(LocalDate f) { this.fechaExpiracionCertificacion = f; }
    public Long getPlantaAsignadaId() { return plantaAsignadaId; } public void setPlantaAsignadaId(Long p) { this.plantaAsignadaId = p; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
