package cl.duoc.vientosur.generadores;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del microservicio ms-generadores.
 *
 * QUE HACE ESTE MICROSERVICIO:
 *  - Gestiona el CRUD de los GENERADORES individuales (aerogeneradores,
 *    paneles fotovoltaicos, turbinas hidraulicas) que componen una planta
 *    de generacion electrica de VientoSur Energia.
 *  - Cada generador pertenece a una planta a traves del campo plantaId.
 *  - Es CONSUMIDOR de ms-plantas: antes de aceptar un generador valida
 *    que la planta a la que se asocia exista, y para el endpoint
 *    /api/v1/generadores/{id}/detalle hace una llamada HTTP via WebClient
 *    para "enriquecer" la respuesta con los datos completos de la planta.
 *
 * ANOTACION @SpringBootApplication:
 *  - Combina tres anotaciones en una:
 *      @Configuration       -> indica que la clase puede contener @Bean.
 *      @EnableAutoConfiguration -> activa la auto-configuracion de Spring
 *                                  Boot segun las dependencias del pom.xml.
 *      @ComponentScan       -> escanea este paquete (cl.duoc.vientosur.generadores)
 *                              y todos sus subpaquetes en busca de @Component,
 *                              @Service, @Repository, @RestController,
 *                              @Configuration, etc.
 *
 * IMPORTANTE PARA LA DEFENSA:
 *  - Si pones esta clase en un paquete distinto del de los controladores,
 *    Spring no los encontrara y los endpoints devolveran 404. Por eso TODOS
 *    los paquetes (controller, service, repository, client, config, etc.)
 *    deben colgar de cl.duoc.vientosur.generadores.
 *
 * COMO SE EJECUTA:
 *  - Desde Maven:    mvn spring-boot:run
 *  - Desde el JAR:   java -jar target/ms-generadores-1.0.0.jar
 *  - Desde IntelliJ: clic en el boton "play" junto al main de esta clase.
 *
 * Puerto definido en application.properties: 8082
 * Path base de los endpoints: /api/v1/generadores
 *
 * NOTA SOBRE EL PATRON DE MICROSERVICIOS:
 *  - Cada MS es independiente: su propio puerto, su propia BD (en este
 *    proyecto, datos en memoria), su propio ciclo de vida.
 *  - Se comunican entre si via HTTP (REST) usando WebClient o RestTemplate.
 *  - Esto permite escalar, desplegar y desarrollar cada servicio por
 *    separado, sin afectar a los demas.
 */
@SpringBootApplication
public class MsGeneradoresApplication {
    public static void main(String[] args) {
        // SpringApplication.run inicia el contenedor de Spring, levanta el
        // servidor web embebido (Tomcat por defecto) y deja la app escuchando
        // peticiones HTTP en el puerto configurado (8082 en este MS).
        SpringApplication.run(MsGeneradoresApplication.class, args);
    }
}
