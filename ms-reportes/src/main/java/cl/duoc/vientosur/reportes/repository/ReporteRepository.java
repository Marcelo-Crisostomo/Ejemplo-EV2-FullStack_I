package cl.duoc.vientosur.reportes.repository;

import cl.duoc.vientosur.reportes.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * REPOSITORY - ReporteRepository (Spring Data JPA).
 *
 * Al extender JpaRepository<Reporte, Long>, Spring Data genera en tiempo
 * de arranque la implementacion con los metodos save/findById/findAll/
 * existsById/deleteById que el Service necesita. No hay que escribir SQL.
 *
 * PERSISTENCIA:
 *  Los reportes generados se guardan en H2 file-based (./data/reportesdb)
 *  y sobreviven al reinicio del MS.
 *
 * NO HAY DATALOADER:
 *  A diferencia de ms-plantas o ms-contratos, aqui NO precargamos reportes.
 *  Un reporte se construye consultando a los demas MS en tiempo real;
 *  precargar datos ficticios romperia la coherencia con telemetria,
 *  inyeccion y contratos.
 */
public interface ReporteRepository extends JpaRepository<Reporte, Long> {
}
