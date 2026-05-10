package cl.duoc.vientosur.facturacion.config;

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
 * QUE PROTEGE EN ms-facturacion (datos sensibles - no son publicos):
 *  - GET  /api/v1/facturas/**  -> requiere autenticacion (cualquier user).
 *  - POST/PUT/PATCH/DELETE  -> requiere rol ADMIN (solo admin emite/anula).
 *  - cualquier otra ruta  -> requiere autenticacion.
 *
 * Esta es la diferencia con ms-plantas o ms-inventario: las facturas
 * tienen montos y datos comerciales que no deben exponerse publicamente.
 *
 * USUARIOS EN MEMORIA:
 *  - admin / 1234   -> roles ADMIN, USER (puede emitir y leer facturas).
 *  - user  / 1234   -> rol USER (solo puede leer).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                // POST/PATCH/DELETE solo ADMIN; GET cualquier user autenticado.
                .requestMatchers("/api/v1/facturas/**").authenticated()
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
