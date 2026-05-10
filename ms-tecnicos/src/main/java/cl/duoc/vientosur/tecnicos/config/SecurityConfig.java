package cl.duoc.vientosur.tecnicos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuracion de Spring Security 6 - patron simple visto en clase.
 *
 * QUE PROTEGE EN ms-tecnicos:
 *  - GET  /api/v1/tecnicos/{id}/elegibilidad/**     -> publico (regla R5).
 *  - GET  /api/v1/tecnicos/{id}/certificacion-vigente -> publico (regla R5).
 *  - resto de endpoints  -> requiere autenticacion.
 *
 * Los endpoints publicos son los que ms-mantencion consume via WebClient
 * para validar la regla R5 (tecnico certificado y vigente). Mantenerlos
 * publicos simplifica la integracion entre microservicios; en produccion
 * se reforzaria con un token de servicio.
 *
 * USUARIOS EN MEMORIA:
 *  - admin / 1234
 *  - user  / 1234
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                // Endpoints publicos que ms-mantencion consume para validar R5.
                .requestMatchers("/api/v1/tecnicos/*/elegibilidad/**").permitAll()
                .requestMatchers("/api/v1/tecnicos/*/certificacion-vigente").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService users() {
        UserDetails admin = User.withUsername("admin")
                .password("{noop}1234")
                .roles("ADMIN", "USER")
                .build();
        UserDetails user = User.withUsername("user")
                .password("{noop}1234")
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(admin, user);
    }
}
