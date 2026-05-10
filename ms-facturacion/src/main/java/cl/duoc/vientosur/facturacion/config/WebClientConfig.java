package cl.duoc.vientosur.facturacion.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuracion de WebClient - patron simple visto en clase.
 *
 * QUE HACE:
 *  Construye el WebClient que ms-facturacion usa para hablar con
 *  ms-contratos. Esto materializa la regla R4: al emitir factura,
 *  consultamos el saldo del PPA y registramos el consumo en el MS duenio
 *  del dato.
 *
 * La URL se lee de application.properties con default a localhost:8088.
 * Las credenciales admin/1234 viajan por defecto en cada peticion.
 */
@Configuration
public class WebClientConfig {

    @Value("${msvc.contratos.url:http://localhost:8088}")
    private String contratosUrl;

    /** WebClient apuntando a ms-contratos (puerto 8088). */
    @Bean
    public WebClient contratosWebClient() {
        return WebClient.builder()
                .baseUrl(contratosUrl)
                .defaultHeaders(h -> h.setBasicAuth("admin", "1234"))
                .build();
    }
}
