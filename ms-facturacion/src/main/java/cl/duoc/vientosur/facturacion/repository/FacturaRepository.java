package cl.duoc.vientosur.facturacion.repository;

import cl.duoc.vientosur.facturacion.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY - FacturaRepository (Spring Data JPA).
 *
 * METODO DERIVADO:
 *  - findByContratoId(Long): WHERE contrato_id = ?
 *    Util para mostrar el historial de facturas de un PPA.
 */
public interface FacturaRepository extends JpaRepository<Factura, Long> {
    List<Factura> findByContratoId(Long contratoId);
}
