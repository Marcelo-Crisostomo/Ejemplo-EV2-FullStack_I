package cl.duoc.vientosur.reportes.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Map;

/**
 * CONVERTER JPA - Map<String,Object> <-> String JSON.
 *
 * El campo "contenido" del Reporte es un Map con datos heterogeneos
 * (numeros, listas, otros maps) consolidados desde 3 microservicios.
 * JPA no sabe persistir un Map<String,Object> directamente: necesita un
 * tipo simple (String, Number, Date, etc.).
 *
 * Solucion: serializamos el Map a String JSON antes de guardarlo en la
 * columna (CLOB) y lo deserializamos al leerlo de la BD. Jackson
 * (ObjectMapper) viene incluido en Spring Boot Web; no requiere
 * dependencias extra.
 *
 * @Converter(autoApply = false): solo se aplica donde se declare
 * explicitamente con @Convert(converter = MapToJsonConverter.class).
 */
@Converter
public class MapToJsonConverter implements AttributeConverter<Map<String, Object>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(Map<String, Object> attribute) {
        try {
            return attribute == null ? null : MAPPER.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalStateException("Error serializando contenido a JSON", e);
        }
    }

    @Override
    public Map<String, Object> convertToEntityAttribute(String dbData) {
        try {
            return dbData == null ? null : MAPPER.readValue(dbData, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Error deserializando contenido desde JSON", e);
        }
    }
}
