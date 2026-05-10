package cl.duoc.vientosur.reportes.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuracion de WebClient - patron simple visto en clase.
 *
 * QUE HACE:
 *  ms-reportes consume TRES microservicios para consolidar la informacion
 *  regulatoria, asi que aqui se construyen TRES WebClient distintos:
 *   - telemetriaWebClient -> ms-telemetria (lecturas).
 *   - inyeccionWebClient  -> ms-inyeccion  (energia inyectada al CEN).
 *   - contratosWebClient  -> ms-contratos  (contratos vigentes).
 *
 * Cada uno tiene su URL leida de application.properties con default a
 * localhost. Todos comparten la misma auth basica admin/1234.
 */
@Configuration
public class WebClientConfig {

    @Value("${msvc.telemetria.url:http://localhost:8083}")
    private String telemetriaUrl;

    @Value("${msvc.inyeccion.url:http://localhost:8089}")
    private String inyeccionUrl;

    @Value("${msvc.contratos.url:http://localhost:8088}")
    private String contratosUrl;

    /** WebClient apuntando a ms-telemetria (puerto 8083). */
    @Bean
    public WebClient telemetriaWebClient() {
        return WebClient.builder()
                .baseUrl(telemetriaUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }

    /** WebClient apuntando a ms-inyeccion (puerto 8089). */
    @Bean
    public WebClient inyeccionWebClient() {
        return WebClient.builder()
                .baseUrl(inyeccionUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }

    /** WebClient apuntando a ms-contratos (puerto 8088). */
    @Bean
    public WebClient contratosWebClient() {
        return WebClient.builder()
                .baseUrl(contratosUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }
}
