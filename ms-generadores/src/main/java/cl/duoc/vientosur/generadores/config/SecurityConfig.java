package cl.duoc.vientosur.generadores.config;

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
 *  - GET  /api/v1/generadores/**  -> publico.
 *  - POST/PUT/PATCH/DELETE  -> requiere autenticacion.
 *  - cualquier otra ruta  -> requiere autenticacion.
 *
 * USUARIOS EN MEMORIA:
 *  - admin / 1234   -> roles ADMIN, USER.
 *  - user  / 1234   -> rol USER.
 *
 * NOTA INTER-MS: ms-telemetria llama a este MS via WebClient con las
 * credenciales admin/1234 para marcar el generador como INCOMUNICACION
 * (regla R1) o cuando ms-mantencion lo bloquea (regla R2).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/v1/generadores", "/api/v1/generadores/**").permitAll()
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
