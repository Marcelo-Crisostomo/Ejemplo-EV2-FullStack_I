package cl.duoc.vientosur.tecnicos.repository;

import cl.duoc.vientosur.tecnicos.model.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY - TecnicoRepository (Spring Data JPA).
 *
 * METODOS DERIVADOS:
 *  - findByPlantaAsignadaId(Long): WHERE planta_asignada_id = ?
 *  - findByRut(String):            WHERE rut = ? (validacion de unicidad).
 */
public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {
    List<Tecnico> findByPlantaAsignadaId(Long plantaId);
    Optional<Tecnico> findByRut(String rut);
}
