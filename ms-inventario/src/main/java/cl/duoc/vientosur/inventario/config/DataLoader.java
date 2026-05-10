package cl.duoc.vientosur.inventario.config;

import cl.duoc.vientosur.inventario.model.Componente;
import cl.duoc.vientosur.inventario.repository.ComponenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Sembrado de 4 componentes iniciales.
 *
 * El componente "INVERSOR-PV" se siembra con stock=0 a proposito: es el
 * caso ideal para demostrar la regla R3 (genera SolicitudCompra automatica
 * al hacer POST /reservar?codigoComponente=INVERSOR-PV).
 *
 * Como la BD es H2 file-based, los datos persisten entre arranques. Por
 * eso usamos count()==0 para no duplicar al reiniciar.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final ComponenteRepository repository;

    public DataLoader(ComponenteRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("BD ya tiene {} componentes, no se siembran datos", repository.count());
            return;
        }
        log.info("Sembrando 4 componentes iniciales...");
        repository.save(new Componente(null, "ASPA-V90", "Aspa Vestas V90 Repuesto", 1L, 2, 1, "Vestas Chile", 18500000.0));
        // Stock 0 para forzar el flujo de SolicitudCompra al reservar (R3).
        repository.save(new Componente(null, "INVERSOR-PV", "Inversor 50kW JinkoSolar", 2L, 0, 2, "JinkoSolar SA", 4200000.0));
        repository.save(new Componente(null, "RODETE-PEL", "Rodete Pelton 2.5MW", 3L, 1, 1, "Hidromecanica Sur Ltda", 12300000.0));
        repository.save(new Componente(null, "SENSOR-VOLT", "Sensor de voltaje 690V", 1L, 5, 3, "Schneider Electric", 280000.0));
        log.info("{} componentes sembrados", repository.count());
    }
}
