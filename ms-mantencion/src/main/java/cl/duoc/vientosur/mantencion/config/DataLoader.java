package cl.duoc.vientosur.mantencion.config;

import cl.duoc.vientosur.mantencion.repository.OrdenMantencionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataLoader - sin datos iniciales para mantenciones.
 *
 * A diferencia de otros MS, las ordenes de mantencion no se siembran
 * porque cada orden dispara reglas R2/R3/R5 cross-service que
 * complicarian el seed (tendrian que llamar a ms-tecnicos, ms-inventario,
 * ms-generadores al arranque).
 *
 * Las ordenes se crean via POST desde Postman para demostrar el flujo
 * completo de las reglas.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final OrdenMantencionRepository repository;

    public DataLoader(OrdenMantencionRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        log.info("ms-mantencion arranco. Ordenes existentes en BD: {}", repository.count());
    }
}
