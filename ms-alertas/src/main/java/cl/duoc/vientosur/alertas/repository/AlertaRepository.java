package cl.duoc.vientosur.alertas.repository;

import cl.duoc.vientosur.alertas.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY - AlertaRepository (Spring Data JPA).
 *
 * METODOS DERIVADOS:
 *  - findByGeneradorId(Long): WHERE generador_id = ?
 *  - findByEstado(String):    WHERE estado = ? (ABIERTA / CERRADA)
 */
public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    /** Alertas de un generador especifico. */
    List<Alerta> findByGeneradorId(Long generadorId);

    /** Alertas en un estado dado (ABIERTA / CERRADA). */
    List<Alerta> findByEstado(String estado);
}
