package cl.duoc.vientosur.telemetria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL DEL MICROSERVICIO ms-telemetria
 *
 * Esta clase es el PUNTO DE ENTRADA del microservicio. Cuando ejecutamos
 * "mvn spring-boot:run" o "java -jar ms-telemetria.jar", el JVM busca
 * el metodo main() de esta clase y arranca todo el contexto de Spring.
 *
 * RESPONSABILIDAD DEL MS:
 *  - Recibir y almacenar lecturas de telemetria (potencia, voltaje, corriente,
 *    frecuencia) de los generadores cada 15 minutos.
 *  - Implementar la REGLA R1: la telemetria es obligatoria cada 15 minutos.
 *    Si un generador deja de enviar datos, este MS lo detecta, dispara una
 *    alerta y marca el generador como INCOMUNICACION.
 *
 * UBICACION EN LA ARQUITECTURA DE MICROSERVICIOS:
 *  - Puerto: 8083
 *  - Path base: /api/v1/telemetria
 *  - Consume: ms-generadores (puerto 8082) y ms-alertas (puerto 8084) via WebClient.
 *
 * ANOTACION @SpringBootApplication:
 *  - Es una anotacion compuesta que combina:
 *      @Configuration       -> permite definir beans con @Bean.
 *      @EnableAutoConfiguration -> Spring Boot configura automaticamente
 *                                  todo lo que detecte en el classpath
 *                                  (Tomcat embebido, Jackson, Validation, etc.).
 *      @ComponentScan       -> escanea este paquete y subpaquetes en busca
 *                              de @RestController, @Service, @Repository,
 *                              @Component, @Configuration.
 *
 * POR QUE UN MICROSERVICIO INDEPENDIENTE PARA TELEMETRIA:
 *  - La telemetria genera MUCHISIMOS datos (1 lectura cada 15 min por
 *    generador). Aislarla en su propio MS permite escalarla, monitorearla
 *    y desplegarla de forma independiente del resto del sistema.
 *  - Si este MS se cae, el resto del sistema (plantas, mantencion, etc.)
 *    sigue funcionando: ese es el principio de "fallo aislado" de
 *    los microservicios.
 */
@SpringBootApplication
public class MsTelemetriaApplication {
    public static void main(String[] args) {
        // SpringApplication.run() inicia el contexto: levanta Tomcat embebido,
        // crea todos los beans (controllers, services, repositories, clients)
        // e inyecta sus dependencias automaticamente.
        SpringApplication.run(MsTelemetriaApplication.class, args);
    }
}
