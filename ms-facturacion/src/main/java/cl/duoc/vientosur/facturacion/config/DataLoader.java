package cl.duoc.vientosur.facturacion.config;

import cl.duoc.vientosur.facturacion.repository.FacturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataLoader - sin sembrado de facturas iniciales.
 *
 * Las facturas se generan via POST /api/v1/facturas (metodo emitir),
 * porque cada emision dispara la regla R4 (registrar consumo en
 * ms-contratos via WebClient). Sembrarlas al arranque introduciria
 * dependencias cross-service en el bootstrap.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final FacturaRepository repository;

    public DataLoader(FacturaRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        log.info("ms-facturacion arranco. Facturas existentes en BD: {}", repository.count());
    }
}
