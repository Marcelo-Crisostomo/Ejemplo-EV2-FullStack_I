package cl.duoc.vientosur.telemetria.config;

import cl.duoc.vientosur.telemetria.model.Lectura;
import cl.duoc.vientosur.telemetria.repository.LecturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Sembrado de lecturas iniciales para que la API tenga datos al arrancar.
 *
 * Las lecturas se separan en bloques de 15 minutos para poder probar
 * inmediatamente la regla R1 (verificarContinuidad) desde Postman.
 *
 * Como la BD H2 esta en memoria, este DataLoader corre cada vez que se
 * reinicia el MS (la condicion count() == 0 es siempre true al arranque).
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final LecturaRepository repository;

    public DataLoader(LecturaRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        log.info("Sembrando lecturas iniciales en H2...");
        // Hora exacta actual (sin minutos/segundos) para tener bloques limpios.
        LocalDateTime base = LocalDateTime.now().withSecond(0).withNano(0).withMinute(0);
        repository.save(new Lectura(null, 1L, base, 1.85, 690.0, 2680.0, 50.0, "OK"));
        repository.save(new Lectura(null, 1L, base.plusMinutes(15), 1.92, 690.0, 2780.0, 50.1, "OK"));
        repository.save(new Lectura(null, 2L, base, 1.78, 690.0, 2580.0, 50.0, "OK"));
        log.info("{} lecturas sembradas", repository.count());
    }
}
