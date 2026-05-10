package cl.duoc.vientosur.mantencion.repository;

import cl.duoc.vientosur.mantencion.model.OrdenMantencion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY - OrdenMantencionRepository (Spring Data JPA).
 *
 * METODOS DERIVADOS:
 *  - findByGeneradorId(Long): WHERE generador_id = ?
 *  - findByEstado(String):    WHERE estado = ?
 */
public interface OrdenMantencionRepository extends JpaRepository<OrdenMantencion, Long> {
    List<OrdenMantencion> findByGeneradorId(Long generadorId);
    List<OrdenMantencion> findByEstado(String estado);
}
