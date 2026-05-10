package cl.duoc.vientosur.reportes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * DTO (Data Transfer Object) - ReporteRequestDto
 *
 * Es el objeto que el cliente envia en el body del POST /api/v1/reportes
 * para SOLICITAR la generacion de un reporte. NO es el reporte ya generado;
 * es la "orden de trabajo" para que el ReporteService lo construya.
 *
 * VALIDACIONES (Bean Validation - JSR-380):
 *  - tipo     : obligatorio y restringido a 3 valores (CEN, SEC, GERENCIAL).
 *  - periodo  : obligatorio, debe respetar formato YYYY-MM.
 *  - plantaId : obligatorio y positivo (no se acepta 0 ni negativo).
 *
 * Cuando el controller anota el parametro con @Valid, Spring corre estas
 * validaciones. Si alguna falla, lanza MethodArgumentNotValidException, que
 * el GlobalExceptionHandler traduce a HTTP 400 con detalles por campo.
 *
 * EJEMPLO DE JSON DE ENTRADA:
 *  {
 *      "tipo": "CEN",
 *      "periodo": "2026-04",
 *      "plantaId": 3
 *  }
 */
public class ReporteRequestDto {

    // Restringe el tipo a tres autoridades regulatorias / destinatarios.
    // Si llega "PRIVADO" se rechaza con 400.
    @NotBlank
    @Pattern(regexp = "CEN|SEC|GERENCIAL", message = "Tipo de reporte invalido")
    private String tipo;

    // Periodo en formato YYYY-MM. La regex \d{4}-\d{2} bloquea formatos
    // como "abril 2026" o "2026/04" que romperian la consolidacion.
    @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}", message = "Periodo formato YYYY-MM")
    private String periodo;

    // La planta debe existir en ms-plantas. Aqui solo validamos que sea un
    // id positivo; la existencia real se verifica al consumir los otros MS.
    @NotNull @Positive
    private Long plantaId;

    // Getters y setters: indispensables para que Jackson deserialice el JSON
    // entrante en este DTO antes de pasarselo al controller.
    public String getTipo() { return tipo; } public void setTipo(String t) { this.tipo = t; }
    public String getPeriodo() { return periodo; } public void setPeriodo(String p) { this.periodo = p; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
}
