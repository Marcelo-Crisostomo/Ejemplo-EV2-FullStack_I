package cl.duoc.vientosur.generadores.repository;

import cl.duoc.vientosur.generadores.model.Generador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY - GeneradorRepository
 *
 * Interfaz Spring Data JPA. Spring genera la implementacion en runtime.
 *
 * METODOS HEREDADOS DE JpaRepository<Generador, Long>:
 *  save, findById, findAll, existsById, deleteById, count, etc.
 *
 * METODO DERIVADO POR NOMBRE:
 *  findByPlantaId(Long) -> SELECT * FROM generadores WHERE planta_id = ?
 */
public interface GeneradorRepository extends JpaRepository<Generador, Long> {

    /** Filtra generadores por planta (FK logica hacia ms-plantas). */
    List<Generador> findByPlantaId(Long plantaId);
}
