package cl.duoc.vientosur.inventario.repository;

import cl.duoc.vientosur.inventario.model.Componente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY - ComponenteRepository (Spring Data JPA).
 *
 * METODOS DERIVADOS:
 *  - findByCodigo(String):  WHERE codigo = ? (SKU del repuesto, regla R3).
 *  - findByPlantaId(Long):  WHERE planta_id = ?
 */
public interface ComponenteRepository extends JpaRepository<Componente, Long> {
    Optional<Componente> findByCodigo(String codigo);
    List<Componente> findByPlantaId(Long plantaId);
}
