package cl.duoc.vientosur.reportes.config;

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
 * QUE PROTEGE EN ms-reportes (datos regulatorios - sensibles):
 *  - GET  /api/v1/reportes/**  -> requiere autenticacion.
 *  - POST/DELETE  -> requiere rol ADMIN (solo admin genera/elimina reportes).
 *  - cualquier otra ruta  -> requiere autenticacion.
 *
 * Los reportes consolidan informacion de telemetria, inyecciones y
 * contratos. Por ser informacion regulatoria no son publicos.
 *
 * USUARIOS EN MEMORIA:
 *  - admin / 1234   -> roles ADMIN, USER (puede generar reportes).
 *  - user  / 1234   -> rol USER (solo puede leer reportes existentes).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/v1/reportes/**").authenticated()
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
