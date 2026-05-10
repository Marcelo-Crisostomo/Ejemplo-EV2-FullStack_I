package cl.duoc.vientosur.contratos.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) - ContratoDto
 *
 * QUE ES UN DTO:
 *  - Es un objeto que se usa SOLO para transportar datos entre el cliente
 *    (Postman, frontend, ms-facturacion) y el controlador.
 *  - No representa la entidad real: por ejemplo, no incluye el contador
 *    energiaConsumidaMwhPeriodo porque ese valor lo administra el servidor,
 *    no el cliente.
 *
 * POR QUE SEPARAR DTO DE MODEL:
 *  1) Seguridad: el cliente no puede inyectar valores que rompan la R4
 *     (no puede setear directamente "consumido = 0" para resetear el saldo).
 *  2) Validaciones de Bean Validation (@NotBlank, @Pattern, etc.) se
 *     concentran aqui, dejando el modelo limpio.
 *  3) Estabilidad de la API: si el modelo cambia internamente, el contrato
 *     publico (DTO) puede mantenerse igual.
 *
 * VALIDACIONES IMPORTANTES:
 *  - numeroContrato debe seguir el patron PPA-XXXX (formato corporativo).
 *  - clienteRut debe seguir el formato chileno NNNNNNNN-D (con digito K).
 *  - fechaFin debe ser FUTURA (@Future) - no se aceptan contratos vencidos.
 *  - precioMwh y energiaComprometidaMwhMensual deben ser positivos.
 *
 * COMO LO USA EL CONTROLADOR:
 *      @PostMapping
 *      public ResponseEntity<...> crear(@Valid @RequestBody ContratoDto dto) {...}
 *  La anotacion @Valid dispara las validaciones declaradas aqui. Si alguna
 *  falla, Spring lanza MethodArgumentNotValidException, que el
 *  GlobalExceptionHandler captura y transforma en HTTP 400 con detalles.
 */
public class ContratoDto {

    // Numero corporativo del contrato. Patron obligatorio: PPA seguido de 4 a 6 digitos.
    @NotBlank @Size(max = 30)
    @Pattern(regexp = "PPA-\\d{4,6}", message = "Formato esperado: PPA-XXXX")
    private String numeroContrato;

    // RUT chileno del cliente. Acepta digito verificador numerico o "K".
    @NotBlank
    @Pattern(regexp = "\\d{7,8}-[\\dkK]")
    private String clienteRut;

    // Razon social del cliente. Entre 3 y 100 caracteres para evitar valores absurdos.
    @NotBlank @Size(min = 3, max = 100)
    private String clienteNombre;

    // Fecha de inicio del contrato (puede ser pasada para cargar contratos historicos).
    @NotNull
    private LocalDate fechaInicio;

    // Fecha de termino. @Future obliga a que sea posterior a hoy: no se permite
    // crear un contrato ya vencido.
    @NotNull @Future
    private LocalDate fechaFin;

    // Precio en CLP por MWh acordado. Debe ser estrictamente positivo.
    @NotNull @Positive
    private Double precioMwh;

    // R4 - tope mensual de energia que el cliente puede consumir bajo este contrato.
    @NotNull @Positive
    private Double energiaComprometidaMwhMensual;

    // Estado opcional al crear (por defecto el service asume ACTIVO).
    @Pattern(regexp = "ACTIVO|SUSPENDIDO|TERMINADO")
    private String estado;

    // Getters y setters - obligatorios para que Jackson deserialice el JSON
    // entrante a este objeto y para que el service pueda leer los valores.
    public String getNumeroContrato() { return numeroContrato; } public void setNumeroContrato(String n) { this.numeroContrato = n; }
    public String getClienteRut() { return clienteRut; } public void setClienteRut(String c) { this.clienteRut = c; }
    public String getClienteNombre() { return clienteNombre; } public void setClienteNombre(String c) { this.clienteNombre = c; }
    public LocalDate getFechaInicio() { return fechaInicio; } public void setFechaInicio(LocalDate f) { this.fechaInicio = f; }
    public LocalDate getFechaFin() { return fechaFin; } public void setFechaFin(LocalDate f) { this.fechaFin = f; }
    public Double getPrecioMwh() { return precioMwh; } public void setPrecioMwh(Double p) { this.precioMwh = p; }
    public Double getEnergiaComprometidaMwhMensual() { return energiaComprometidaMwhMensual; }
    public void setEnergiaComprometidaMwhMensual(Double e) { this.energiaComprometidaMwhMensual = e; }
    public String getEstado() { return estado; } public void setEstado(String e) { this.estado = e; }
}
