package cl.duoc.vientosur.telemetria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuracion de WebClient - patron simple visto en clase.
 *
 * QUE HACE:
 *  Construye los DOS WebClient que usa ms-telemetria:
 *   - generadoresWebClient: para validar el generador y marcarlo como
 *     INCOMUNICACION cuando faltan lecturas (regla R1).
 *   - alertasWebClient: para emitir alertas DATOS_FALTANTES (regla R1).
 *
 * Ambos comparten la misma configuracion: baseUrl + auth basica admin/1234.
 * Las URLs se leen de application.properties con defaults a localhost.
 */
@Configuration
public class WebClientConfig {

    @Value("${msvc.generadores.url:http://localhost:8082}")
    private String generadoresUrl;

    @Value("${msvc.alertas.url:http://localhost:8084}")
    private String alertasUrl;

    /** WebClient apuntando a ms-generadores (puerto 8082). */
    @Bean
    public WebClient generadoresWebClient() {
        return WebClient.builder()
                .baseUrl(generadoresUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }

    /** WebClient apuntando a ms-alertas (puerto 8084). */
    @Bean
    public WebClient alertasWebClient() {
        return WebClient.builder()
                .baseUrl(alertasUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }
}
