package cl.duoc.vientosur.contratos.repository;

import cl.duoc.vientosur.contratos.model.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * REPOSITORY - ContratoRepository (Spring Data JPA).
 *
 * METODO DERIVADO:
 *  - findByNumeroContrato(String): WHERE numero_contrato = ?
 *    Util para que ms-facturacion busque por la referencia humana
 *    (ej. "PPA-1001") en lugar del id interno.
 */
public interface ContratoRepository extends JpaRepository<Contrato, Long> {
    Optional<Contrato> findByNumeroContrato(String numero);
}
