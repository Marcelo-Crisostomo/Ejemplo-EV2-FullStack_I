package cl.duoc.vientosur.inyeccion.config;

import cl.duoc.vientosur.inyeccion.model.Inyeccion;
import cl.duoc.vientosur.inyeccion.repository.InyeccionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Sembrado de 3 inyecciones iniciales (mezcla de REPORTADO_CEN y PENDIENTE).
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final InyeccionRepository repository;

    public DataLoader(InyeccionRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("BD ya tiene {} inyecciones, no se siembran datos", repository.count());
            return;
        }
        log.info("Sembrando 3 inyecciones iniciales...");
        repository.save(new Inyeccion(null, 1L, 1L, LocalDate.now().minusDays(1), "2026-04", 38.5, "REPORTADO_CEN"));
        repository.save(new Inyeccion(null, 2L, 1L, LocalDate.now().minusDays(1), "2026-04", 39.0, "REPORTADO_CEN"));
        repository.save(new Inyeccion(null, 4L, 2L, LocalDate.now().minusDays(1), "2026-04", 22.4, "PENDIENTE"));
        log.info("{} inyecciones sembradas", repository.count());
    }
}
