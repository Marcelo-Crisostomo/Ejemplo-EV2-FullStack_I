package cl.duoc.vientosur.plantas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del microservicio ms-plantas.
 *
 * QUE HACE ESTE MICROSERVICIO:
 *  - Gestiona el CRUD de las plantas/parques de generacion electrica
 *    (eolica, fotovoltaica, hidroelectrica) de la empresa VientoSur Energia.
 *  - Es el "MS base" del sistema: todos los demas MS hacen referencia a una
 *    plantaId. Por ejemplo, ms-generadores valida que la planta exista
 *    consumiendo este MS via WebClient.
 *
 * ANOTACION @SpringBootApplication:
 *  - Es la combinacion de tres anotaciones en una:
 *      @Configuration       -> indica que la clase puede contener @Bean.
 *      @EnableAutoConfiguration -> activa la auto-configuracion de Spring Boot
 *                                  (decide que beans crear segun las dependencias).
 *      @ComponentScan       -> escanea este paquete (cl.duoc.vientosur.plantas)
 *                              y todos sus subpaquetes en busca de @Component,
 *                              @Service, @Repository, @RestController, etc.
 *
 * IMPORTANTE PARA LA DEFENSA:
 *  - Si pones esta clase en un paquete distinto de los controladores, Spring
 *    no los encontrara y tus endpoints devolveran 404. Por eso TODOS los
 *    paquetes (controller, service, repository, etc.) deben colgar de
 *    cl.duoc.vientosur.plantas.
 *
 * COMO SE EJECUTA:
 *  - Desde Maven:    mvn spring-boot:run
 *  - Desde el JAR:   java -jar target/ms-plantas-1.0.0.jar
 *  - Desde IntelliJ: clic en el boton "play" junto al main de esta clase.
 *
 * Puerto definido en application.properties: 8081
 */
@SpringBootApplication
public class MsPlantasApplication {
    public static void main(String[] args) {
        // SpringApplication.run inicia el contenedor de Spring, levanta el
        // servidor web embebido (Tomcat por defecto) y deja la app escuchando
        // peticiones HTTP en el puerto configurado.
        SpringApplication.run(MsPlantasApplication.class, args);
    }
}
