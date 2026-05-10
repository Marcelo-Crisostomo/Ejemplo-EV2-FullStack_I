package cl.duoc.vientosur.plantas.config;

import cl.duoc.vientosur.plantas.model.Planta;
import cl.duoc.vientosur.plantas.repository.PlantaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataLoader - sembrado de datos iniciales.
 *
 * Reemplaza al @PostConstruct que teniamos en el Repository cuando la
 * persistencia era ConcurrentHashMap. Como ahora usamos JPA con una BD
 * real, el Repository es solo una interfaz y no admite @PostConstruct.
 *
 * COMO FUNCIONA:
 *  - Spring detecta este bean (@Component) y, como implementa
 *    CommandLineRunner, ejecuta su metodo run() al arrancar el MS.
 *  - Solo siembra si la tabla esta vacia (count() == 0). Asi al reiniciar
 *    no se duplican filas.
 *
 * Las 3 plantas iniciales corresponden a los 3 tipos de fuente para que
 * en la defensa se pueda demostrar todos los flujos del dominio.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final PlantaRepository repository;

    public DataLoader(PlantaRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("BD ya tiene {} plantas, no se siembran datos iniciales", repository.count());
            return;
        }
        log.info("Sembrando 3 plantas iniciales...");
        repository.save(new Planta(null, "Parque Eolico Punta Corona", "EOLICA", "Los Lagos",
                "Ancud", -41.8697, -73.8203, 36.0, "OPERATIVA"));
        repository.save(new Planta(null, "Planta Fotovoltaica Cochrane", "FOTOVOLTAICA", "Aysen",
                "Cochrane", -47.2547, -72.5697, 4.0, "OPERATIVA"));
        repository.save(new Planta(null, "Minicentral Rio Petrohue", "HIDROELECTRICA", "Los Lagos",
                "Puerto Varas", -41.1565, -72.4163, 2.5, "OPERATIVA"));
        log.info("Sembrado completo: {} plantas en BD", repository.count());
    }
}
