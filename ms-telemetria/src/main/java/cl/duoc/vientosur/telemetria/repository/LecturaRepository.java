package cl.duoc.vientosur.telemetria.repository;

import cl.duoc.vientosur.telemetria.model.Lectura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REPOSITORY - LecturaRepository (Spring Data JPA).
 *
 * Spring genera la implementacion en runtime a partir de los nombres
 * de los metodos.
 *
 * METODOS DERIVADOS:
 *  - findByGeneradorId(Long)
 *      -> SELECT * FROM lecturas WHERE generador_id = ?
 *  - findByGeneradorIdAndTimestampBetween(Long, LocalDateTime, LocalDateTime)
 *      -> SELECT * FROM lecturas
 *         WHERE generador_id = ? AND timestamp BETWEEN ? AND ?
 *      Lo usa el Service para verificar continuidad cada 15 minutos (R1).
 */
public interface LecturaRepository extends JpaRepository<Lectura, Long> {

    /** Lecturas de un generador especifico. */
    List<Lectura> findByGeneradorId(Long generadorId);

    /** Lecturas de un generador en un rango de tiempo (clave para R1). */
    List<Lectura> findByGeneradorIdAndTimestampBetween(Long generadorId,
                                                      LocalDateTime desde,
                                                      LocalDateTime hasta);
}
