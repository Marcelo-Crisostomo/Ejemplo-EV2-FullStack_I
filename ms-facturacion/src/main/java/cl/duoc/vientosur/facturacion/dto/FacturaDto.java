package cl.duoc.vientosur.facturacion.dto;

import jakarta.validation.constraints.*;

/**
 * DTO (Data Transfer Object) - FacturaDto
 *
 * Es el objeto que viaja en el body del POST /api/v1/facturas. Solo
 * incluye los campos que el cliente DEBE enviar para emitir una factura;
 * el resto (folio, precioMwh, subtotal, iva, total, fechaEmision, estado)
 * los calcula el FacturacionService al momento de emitir.

 * POR QUE TAN POCOS CAMPOS:
 *  - contratoId: identifica contra que PPA se factura. ms-facturacion
 *    consulta a ms-contratos para obtener precioMwh, numeroContrato,
 *    clienteNombre y validar la regla R4 (no superar el saldo).
 *  - periodo: mes que se factura (YYYY-MM). Se valida con regex.
 *  - mwhFacturados: energia consumida en el periodo, dato real medido
 *    en terreno o reportado por el sistema de generacion.
 *
 * VALIDACIONES (Bean Validation / JSR-380):
 *  - @NotNull / @NotBlank: el campo es obligatorio.
 *  - @Positive: el numero debe ser mayor que cero.
 *  - @Pattern: el periodo debe cumplir formato YYYY-MM (ej "2026-04").
 *
 * Si alguna validacion falla cuando llega el JSON, Spring lanza
 * MethodArgumentNotValidException y el GlobalExceptionHandler la traduce
 * a HTTP 400 Bad Request con el detalle por campo.
 */
public class FacturaDto {
    // Id del contrato PPA contra el que se factura. Debe ser positivo.
    @NotNull @Positive
    private Long contratoId;

    // Periodo facturado. El regex YYYY-MM evita formatos invalidos
    // como "abril 2026" o "2026/4".
    @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "Periodo formato YYYY-MM")
    private String periodo;

    // MWh facturados. Debe ser positivo: no se factura energia 0 ni negativa.
    @NotNull @Positive
    private Double mwhFacturados;

    // Getters y setters - necesarios para que Jackson deserialice el JSON entrante.
    public Long getContratoId() { return contratoId; } public void setContratoId(Long c) { this.contratoId = c; }
    public String getPeriodo() { return periodo; } public void setPeriodo(String p) { this.periodo = p; }
    public Double getMwhFacturados() { return mwhFacturados; } public void setMwhFacturados(Double m) { this.mwhFacturados = m; }
}
