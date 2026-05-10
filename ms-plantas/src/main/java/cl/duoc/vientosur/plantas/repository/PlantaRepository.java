package cl.duoc.vientosur.plantas.repository;

import cl.duoc.vientosur.plantas.model.Planta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY - PlantaRepository
 *
 * Interfaz que extiende JpaRepository — patron visto en clase EA2 Clase-1.
 * Spring Data JPA genera automaticamente la implementacion en runtime, asi
 * que aqui solo declaramos las operaciones que necesitamos.
 *
 * METODOS QUE HEREDA DE JpaRepository<Planta, Long>:
 *  - save(Planta)             -> INSERT o UPDATE.
 *  - findById(Long)           -> SELECT por id (Optional).
 *  - findAll()                -> SELECT * FROM plantas.
 *  - existsById(Long)         -> SELECT count() WHERE id = ?.
 *  - deleteById(Long)         -> DELETE WHERE id = ?.
 *  - count(), saveAll(), etc.
 *
 * METODOS DERIVADOS (Spring genera la query desde el nombre):
 *  - findByTipoFuente(String) se traduce a:
 *      SELECT * FROM plantas WHERE tipo_fuente = ?
 *
 * REGLA: el Repository NO sabe nada de HTTP ni de reglas de negocio. Si
 * necesitas un IF complejo, esa logica vive en el Service.
 */
public interface PlantaRepository extends JpaRepository<Planta, Long> {

    /** Filtra plantas por tipo de fuente (EOLICA, FOTOVOLTAICA, HIDROELECTRICA). */
    List<Planta> findByTipoFuente(String tipoFuente);
}
