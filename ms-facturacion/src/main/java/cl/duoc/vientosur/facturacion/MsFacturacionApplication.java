package cl.duoc.vientosur.facturacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL - MsFacturacionApplication
 *
 * Punto de entrada del microservicio ms-facturacion. Cuando se ejecuta
 * "mvn spring-boot:run" o el JAR empaquetado, la JVM busca el metodo
 * main() de esta clase y arranca todo el contexto de Spring Boot.
 *
 * RESPONSABILIDAD DEL MS:
 *  - Generar facturas a clientes (folio, subtotal, IVA 19%, total) a
 *    partir de los MWh consumidos contra un contrato PPA.
 *  - Implementar la REGLA R4: el consumo facturado no puede superar la
 *    energia comprometida en el contrato. La verificacion la realiza
 *    ms-contratos (single source of truth del estado del contrato);
 *    este MS solo CONSULTA mediante WebClient.
 *
 * PUERTO Y RUTA:
 *  - Puerto 8090 (configurado en application.properties).
 *  - Endpoints expuestos bajo /api/v1/facturas.
 *
 * ANOTACION @SpringBootApplication:
 *  - Es un combo de tres anotaciones:
 *      @Configuration: la clase puede definir @Bean.
 *      @EnableAutoConfiguration: Spring Boot configura automaticamente
 *          los componentes en base a las dependencias del classpath
 *          (Tomcat, Jackson, Spring MVC, Spring Security, etc.).
 *      @ComponentScan: busca @Controller, @Service, @Repository,
 *          @Component, @Configuration, etc. dentro de este paquete y
 *          subpaquetes (cl.duoc.vientosur.facturacion.**).
 *
 * QUE PASA AL EJECUTAR main():
 *  1. SpringApplication.run() levanta el contexto IoC.
 *  2. Spring escanea, instancia y conecta (inyecta) los beans.
 *  3. Spring Boot embebe Tomcat y abre el puerto 8090.
 *  4. El MS queda listo para recibir peticiones HTTP.
 */
@SpringBootApplication
public class MsFacturacionApplication {
    /** Metodo main estandar de Java; delega el arranque a Spring Boot. */
    public static void main(String[] args) { SpringApplication.run(MsFacturacionApplication.class, args); }
}
