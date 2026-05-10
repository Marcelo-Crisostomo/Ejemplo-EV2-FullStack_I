package cl.duoc.vientosur.telemetria.config;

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
 * QUE PROTEGE:
 *  - GET  /api/v1/telemetria/**  -> publico (lectura libre para dashboards).
 *  - POST/DELETE  -> requiere autenticacion.
 *  - cualquier otra ruta  -> requiere autenticacion.
 *
 * USUARIOS EN MEMORIA:
 *  - admin / 1234
 *  - user  / 1234
 *
 * REGLA R1: este MS verifica la continuidad de las lecturas cada 15 minutos
 * y al detectar bloques sin datos llama via WebClient a ms-alertas y a
 * ms-generadores. Esas llamadas envian basic auth admin/1234.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/v1/telemetria", "/api/v1/telemetria/**").permitAll()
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
