package cl.duoc.vientosur.mantencion.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuracion de WebClient - patron simple visto en clase.
 *
 * QUE HACE:
 *  ms-mantencion orquesta TRES reglas de negocio cada una contra un MS
 *  distinto, asi que tenemos TRES WebClient:
 *   - tecnicosWebClient    -> ms-tecnicos    (regla R5: tecnico certificado).
 *   - inventarioWebClient  -> ms-inventario  (regla R3: stock de repuestos).
 *   - generadoresWebClient -> ms-generadores (regla R2: bloquear generador).
 *
 * Todos comparten la misma configuracion: baseUrl + auth basica admin/1234.
 * Las URLs vienen de application.properties (defaults a localhost).
 */
@Configuration
public class WebClientConfig {

    @Value("${msvc.tecnicos.url:http://localhost:8086}")
    private String tecnicosUrl;

    @Value("${msvc.inventario.url:http://localhost:8087}")
    private String inventarioUrl;

    @Value("${msvc.generadores.url:http://localhost:8082}")
    private String generadoresUrl;

    /** WebClient apuntando a ms-tecnicos (regla R5). */
    @Bean
    public WebClient tecnicosWebClient() {
        return WebClient.builder()
                .baseUrl(tecnicosUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }

    /** WebClient apuntando a ms-inventario (regla R3). */
    @Bean
    public WebClient inventarioWebClient() {
        return WebClient.builder()
                .baseUrl(inventarioUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }

    /** WebClient apuntando a ms-generadores (regla R2). */
    @Bean
    public WebClient generadoresWebClient() {
        return WebClient.builder()
                .baseUrl(generadoresUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }
}
