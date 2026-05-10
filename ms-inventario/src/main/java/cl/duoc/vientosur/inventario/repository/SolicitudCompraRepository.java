package cl.duoc.vientosur.inventario.repository;

import cl.duoc.vientosur.inventario.model.SolicitudCompra;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * REPOSITORY - SolicitudCompraRepository (Spring Data JPA).
 *
 * Solo necesita las operaciones estandar de JpaRepository
 * (save, findById, findAll, count). El historial de solicitudes se consulta
 * en bloque y nunca se modifica desde aqui.
 */
public interface SolicitudCompraRepository extends JpaRepository<SolicitudCompra, Long> {
}
