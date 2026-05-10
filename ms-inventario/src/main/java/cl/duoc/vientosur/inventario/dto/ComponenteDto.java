package cl.duoc.vientosur.inventario.dto;

import jakarta.validation.constraints.*;

/**
 * DTO - ComponenteDto
 *
 * Es el objeto que viaja como JSON entre el cliente (Postman / frontend)
 * y el controlador para crear o actualizar un componente. NO se persiste:
 * es solo el "pasajero" del request HTTP.
 *
 * POR QUE NO RECIBIR DIRECTAMENTE EL MODEL Componente:
 *  1. Seguridad: el cliente no debe poder enviar el id (lo asigna el server).
 *  2. Validacion: aqui declaramos las reglas que protegen al sistema de
 *    datos invalidos. El modelo queda limpio.
 *  3. Versionado: si manana cambia el modelo interno, el DTO puede mantener
 *    su forma para no romper a clientes existentes.
 *
 * VALIDACIONES (Bean Validation - JSR-380):
 *  Cuando el controlador anota el parametro con @Valid, Spring revisa cada
 *  campo. Si alguna validacion falla -> MethodArgumentNotValidException ->
 *  HTTP 400 Bad Request con detalle por campo (gracias a GlobalExceptionHandler).
 *
 * REGLAS APLICADAS:
 *  - codigo: 3 a 30 caracteres, no vacio. Es el SKU usado en busquedas.
 *  - descripcion: hasta 200 caracteres. Texto legible.
 *  - plantaId: positivo (referencia al MS de plantas).
 *  - stock y stockMinimo: cero o positivo (no tiene sentido negativos).
 *  - proveedor: no vacio.
 *  - precioCLP: positivo (un componente con precio 0 es sospechoso).
 */
public class ComponenteDto {
    // SKU unico del componente. Se valida unicidad en el Service.
    @NotBlank @Size(min = 3, max = 30)
    private String codigo;

    // Descripcion humana. Hasta 200 caracteres para evitar payloads muy grandes.
    @NotBlank @Size(max = 200)
    private String descripcion;

    // Id de la planta a la que esta asignado el componente.
    @NotNull @Positive
    private Long plantaId;

    // Stock actual: minimo 0 (no se permiten valores negativos).
    @NotNull @PositiveOrZero
    private Integer stock;

    // Umbral de stock minimo: usado para calcular cantidades de reabastecimiento.
    @NotNull @PositiveOrZero
    private Integer stockMinimo;

    // Proveedor que abastece este componente.
    @NotBlank
    private String proveedor;

    // Precio unitario en pesos chilenos. Debe ser estrictamente positivo.
    @NotNull @Positive
    private Double precioCLP;

    // Getters y setters: requeridos por Jackson para serializar/deserializar.
    public String getCodigo() { return codigo; } public void setCodigo(String c) { this.codigo = c; }
    public String getDescripcion() { return descripcion; } public void setDescripcion(String d) { this.descripcion = d; }
    public Long getPlantaId() { return plantaId; } public void setPlantaId(Long p) { this.plantaId = p; }
    public Integer getStock() { return stock; } public void setStock(Integer s) { this.stock = s; }
    public Integer getStockMinimo() { return stockMinimo; } public void setStockMinimo(Integer s) { this.stockMinimo = s; }
    public String getProveedor() { return proveedor; } public void setProveedor(String p) { this.proveedor = p; }
    public Double getPrecioCLP() { return precioCLP; } public void setPrecioCLP(Double p) { this.precioCLP = p; }
}
