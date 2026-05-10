package cl.duoc.vientosur.inyeccion.repository;

import cl.duoc.vientosur.inyeccion.model.Inyeccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY - InyeccionRepository (Spring Data JPA).
 *
 * METODOS DERIVADOS:
 *  - findByPeriodo(String):
 *      WHERE periodo = ?
 *  - findByPlantaIdAndPeriodo(Long, String):
 *      WHERE planta_id = ? AND periodo = ?
 */
public interface InyeccionRepository extends JpaRepository<Inyeccion, Long> {
    List<Inyeccion> findByPeriodo(String periodo);
    List<Inyeccion> findByPlantaIdAndPeriodo(Long plantaId, String periodo);
}
