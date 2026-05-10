package cl.duoc.vientosur.generadores.config;

import cl.duoc.vientosur.generadores.model.Generador;
import cl.duoc.vientosur.generadores.repository.GeneradorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Sembrado de generadores iniciales (5 equipos repartidos en las 3 plantas).
 *
 * Solo siembra si la tabla esta vacia para evitar duplicados al reiniciar
 * (la BD PostgreSQL es persistente entre arranques).
 *
 * Los plantaId (1, 2, 3) deben coincidir con los ids creados por el
 * DataLoader de ms-plantas para que el endpoint /detalle (que llama via
 * WebClient) responda con datos coherentes.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final GeneradorRepository repository;

    public DataLoader(GeneradorRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("BD ya tiene {} generadores, no se siembran datos", repository.count());
            return;
        }
        log.info("Sembrando 5 generadores iniciales...");
        repository.save(new Generador(null, "AEG-001", 1L, "AEROGENERADOR", "Vestas V90-2.0", 2.0, "OPERATIVO", "2018-04-12"));
        repository.save(new Generador(null, "AEG-002", 1L, "AEROGENERADOR", "Vestas V90-2.0", 2.0, "OPERATIVO", "2018-04-12"));
        repository.save(new Generador(null, "AEG-003", 1L, "AEROGENERADOR", "Vestas V90-2.0", 2.0, "EN_MANTENCION", "2018-04-12"));
        repository.save(new Generador(null, "PV-001",  2L, "PANEL_FOTOVOLTAICO", "JinkoSolar Tiger 540W", 1.0, "OPERATIVO", "2021-06-30"));
        repository.save(new Generador(null, "MHC-001", 3L, "MINICENTRAL_HIDRO", "Pelton 2.5MW", 2.5, "OPERATIVO", "2019-11-15"));
        log.info("Sembrado completo: {} generadores en BD", repository.count());
    }
}
