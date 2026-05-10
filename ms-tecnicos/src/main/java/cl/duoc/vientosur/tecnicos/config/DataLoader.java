package cl.duoc.vientosur.tecnicos.config;

import cl.duoc.vientosur.tecnicos.model.Tecnico;
import cl.duoc.vientosur.tecnicos.repository.TecnicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Sembrado de 4 tecnicos iniciales para demostrar los escenarios de R5:
 *  - Tecnico 1: cert EOLICA vigente, DISPONIBLE -> ELEGIBLE.
 *  - Tecnico 2: cert EOLICA + HIDROELECTRICA vigente -> ELEGIBLE multitipo.
 *  - Tecnico 3: cert FOTOVOLTAICA vigente, EN_TURNO -> ELEGIBLE para fotovoltaica.
 *  - Tecnico 4: certificaciones vencidas -> NO ELEGIBLE.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final TecnicoRepository repository;

    public DataLoader(TecnicoRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("BD ya tiene {} tecnicos, no se siembran datos", repository.count());
            return;
        }
        log.info("Sembrando 4 tecnicos iniciales...");
        repository.save(new Tecnico(null, "11111111-1", "Carlos", "Mansilla", "ELECTRICO",
                List.of("EOLICA"), LocalDate.now().plusYears(1), 1L, "DISPONIBLE"));
        repository.save(new Tecnico(null, "22222222-2", "Patricia", "Soto", "MECANICO",
                List.of("EOLICA", "HIDROELECTRICA"), LocalDate.now().plusMonths(6), 1L, "DISPONIBLE"));
        repository.save(new Tecnico(null, "33333333-3", "Jorge", "Carcamo", "ELECTRONICO",
                List.of("FOTOVOLTAICA"), LocalDate.now().plusMonths(9), 2L, "EN_TURNO"));
        // Caso negativo intencional: certificacion VENCIDA -> R5 detecta que no es elegible.
        repository.save(new Tecnico(null, "44444444-4", "Veronica", "Aros", "GENERAL",
                List.of("EOLICA", "FOTOVOLTAICA", "HIDROELECTRICA"), LocalDate.now().minusDays(10), 3L, "DISPONIBLE"));
        log.info("{} tecnicos sembrados", repository.count());
    }
}
