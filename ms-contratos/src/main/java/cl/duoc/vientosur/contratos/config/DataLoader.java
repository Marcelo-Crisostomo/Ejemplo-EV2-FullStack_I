package cl.duoc.vientosur.contratos.config;

import cl.duoc.vientosur.contratos.model.Contrato;
import cl.duoc.vientosur.contratos.repository.ContratoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Sembrado de 3 contratos PPA iniciales (clientes industriales del sur).
 *
 * Como la BD H2 es file-based, los datos persisten entre reinicios. Por eso
 * el guardia count()==0 evita duplicar al volver a arrancar.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final ContratoRepository repository;

    public DataLoader(ContratoRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("BD ya tiene {} contratos, no se siembran datos", repository.count());
            return;
        }
        log.info("Sembrando 3 contratos PPA iniciales...");
        repository.save(new Contrato(null, "PPA-1001", "76123456-7", "Salmones Australes SA",
                LocalDate.of(2024, 1, 1), LocalDate.of(2027, 12, 31), 65000.0, 1500.0, 0.0, "ACTIVO"));
        repository.save(new Contrato(null, "PPA-1002", "76234567-8", "Industrias Pesqueras del Sur",
                LocalDate.of(2023, 6, 1), LocalDate.of(2028, 5, 31), 62000.0, 800.0, 0.0, "ACTIVO"));
        repository.save(new Contrato(null, "PPA-1003", "96111222-3", "Distribuidora Saesa",
                LocalDate.of(2024, 7, 1), LocalDate.of(2029, 6, 30), 58000.0, 3000.0, 0.0, "ACTIVO"));
        log.info("{} contratos sembrados", repository.count());
    }
}
