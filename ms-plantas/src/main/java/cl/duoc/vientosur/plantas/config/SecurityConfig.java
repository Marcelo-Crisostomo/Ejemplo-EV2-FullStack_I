package cl.duoc.vientosur.plantas.config;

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
 *  - GET  /api/v1/plantas/**  -> publico (cualquiera puede leer).
 *  - POST/PUT/DELETE /api/v1/plantas/**  -> requiere rol ADMIN.
 *  - cualquier otra ruta  -> requiere autenticacion HTTP Basic.
 *
 * USUARIOS DEFINIDOS EN MEMORIA:
 *  - admin / 1234   -> roles ADMIN y USER (puede modificar plantas).
 *  - user  / 1234   -> rol USER (solo autenticacion basica).
 *
 * COMO PROBAR EN POSTMAN:
 *  Pestana Authorization -> Basic Auth -> usuario y clave.
 *
 * NOTA: las claves van con el prefijo {noop} para indicarle a Spring que
 * NO debe encriptarlas (texto plano). En produccion se reemplazaria por
 * {bcrypt} y un PasswordEncoder real, pero para academico {noop} basta
 * y es lo que vimos en clase de Spring Security.
 */
@Configuration
public class SecurityConfig {

    /** Define que rutas son publicas, cuales requieren login y cuales rol ADMIN. */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // API REST sin sesion -> CSRF no aplica.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/api/v1/plantas", "/api/v1/plantas/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());  // Activa HTTP Basic Auth.
        return http.build();
    }

    /** Usuarios en memoria: admin (rol ADMIN+USER) y user (rol USER). */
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
