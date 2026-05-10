package cl.duoc.vientosur.generadores.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuracion del WebClient - patron simple visto en clase.
 *
 * QUE HACE:
 *  Construye el WebClient que ms-generadores usa para hablar con ms-plantas.
 *  Asi, cuando alguien pide GET /api/v1/generadores/{id}/detalle, este MS
 *  consulta a ms-plantas para enriquecer la respuesta con los datos de la
 *  planta a la que pertenece el generador.
 *
 * QUE ES WebClient:
 *  Cliente HTTP reactivo de Spring (paquete spring-webflux). Reemplazo
 *  recomendado del antiguo RestTemplate. Permite consumir APIs REST de
 *  otros microservicios.
 *
 * CONFIGURACION:
 *  - baseUrl: URL del ms-plantas (configurable desde application.properties).
 *  - Authorization Basic admin/1234: viaja por defecto en cada peticion para
 *    que ms-plantas acepte la conexion (los GET son publicos pero queda
 *    listo si se protege en el futuro).
 */
@Configuration
public class WebClientConfig {

    // URL del ms-plantas, leida desde application.properties.
    // Si no esta definida, usa http://localhost:8081 por defecto.
    @Value("${msvc.plantas.url:http://localhost:8081}")
    private String plantasUrl;

    /**
     * Bean WebClient apuntando a ms-plantas. Lo inyecta PlantasClient.
     */
    @Bean
    public WebClient plantasWebClient() {
        return WebClient.builder()
                .baseUrl(plantasUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }
}
