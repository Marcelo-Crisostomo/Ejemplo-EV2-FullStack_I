package cl.duoc.vientosur.contratos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL DEL MICROSERVICIO ms-contratos
 *
 * QUE HACE ESTE MICROSERVICIO:
 *  - Gestiona los contratos PPA (Power Purchase Agreements) entre Viento Sur
 *    Energia y sus clientes (distribuidoras electricas, Transelec, mineras, etc.).
 *  - Implementa la REGLA DE NEGOCIO R4: "no superar el contrato PPA". Por cada
 *    contrato se mantiene cuanta energia (MWh) esta comprometida en el periodo
 *    y cuanta ya se ha consumido. Si una facturacion intenta registrar un
 *    consumo que excede el saldo disponible, se rechaza con HTTP 422.
 *  - Expone endpoints REST bajo /api/v1/contratos en el puerto 8088.
 *  - Es CONSUMIDO por ms-facturacion via WebClient: GET /{id}/saldo y
 *    PATCH /{id}/consumo. De esa manera, antes de emitir una factura,
 *    ms-facturacion verifica el saldo y lo descuenta atomicamente.
 *
 * QUE ES @SpringBootApplication:
 *  - Es una meta-anotacion que combina tres anotaciones esenciales:
 *      1) @Configuration -> esta clase puede definir beans (@Bean).
 *      2) @EnableAutoConfiguration -> Spring Boot configura automaticamente
 *         el servidor Tomcat embebido, MVC, Jackson, validacion, etc., en
 *         base a las dependencias del classpath.
 *      3) @ComponentScan -> escanea sub-paquetes para detectar componentes
 *         (@Service, @Controller, @Repository, @Component, @Configuration).
 *  - Por convencion se ubica en el paquete raiz, asi el escaneo encuentra
 *    todo el codigo del microservicio.
 *
 * COMO ARRANCA:
 *  - SpringApplication.run(...) crea el ApplicationContext, registra todos
 *    los beans, levanta el servidor HTTP y deja el MS escuchando peticiones.
 *  - El puerto se configura en application.properties (server.port=8088).
 *
 * ARQUITECTURA DE MICROSERVICIOS:
 *  - Cada microservicio es un proceso Java independiente con su propio puerto.
 *  - Tiene su propia base de datos (en este proyecto academico, en memoria).
 *  - Se comunica con otros MS solo via HTTP (REST + JSON), nunca compartiendo
 *    bases de datos. Esto se llama "Database per Service".
 */
@SpringBootApplication
public class MsContratosApplication {
    /**
     * Punto de entrada del MS. La JVM ejecuta este metodo y Spring Boot
     * se encarga del resto del bootstrap.
     */
    public static void main(String[] args) {
        SpringApplication.run(MsContratosApplication.class, args);
    }
}
