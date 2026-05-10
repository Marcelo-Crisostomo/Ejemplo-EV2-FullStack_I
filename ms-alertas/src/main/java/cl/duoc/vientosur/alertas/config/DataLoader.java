package cl.duoc.vientosur.alertas.config;

import cl.duoc.vientosur.alertas.model.Alerta;
import cl.duoc.vientosur.alertas.repository.AlertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Sembrado de 1 alerta inicial (ABIERTA) para que la API no este vacia.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final AlertaRepository repository;

    public DataLoader(AlertaRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        log.info("Sembrando alerta inicial en H2...");
        repository.save(new Alerta(null, 3L, "FALLA_SENSOR",
                "Sensor de voltaje no responde", "MEDIA",
                "ABIERTA", LocalDateTime.now().minusHours(3), null));
        log.info("{} alertas sembradas", repository.count());
    }
}
