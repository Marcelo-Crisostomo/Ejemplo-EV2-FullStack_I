package cl.duoc.vientosur.inyeccion.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuracion de WebClient - patron simple visto en clase.
 *
 * QUE HACE:
 *  Construye el WebClient que ms-inyeccion usa para validar telemetria del
 *  generador antes de aceptar una inyeccion al CEN. Encapsula la URL y la
 *  auth basica admin/1234 para no repetirlas en cada llamada del Client.
 *
 * La URL se lee desde application.properties con default a localhost:8083.
 */
@Configuration
public class WebClientConfig {

    @Value("${msvc.telemetria.url:http://localhost:8083}")
    private String telemetriaUrl;

    /** WebClient apuntando a ms-telemetria (puerto 8083). */
    @Bean
    public WebClient telemetriaWebClient() {
        return WebClient.builder()
                .baseUrl(telemetriaUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }
}
