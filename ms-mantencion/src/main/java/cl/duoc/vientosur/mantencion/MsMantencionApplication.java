package cl.duoc.vientosur.mantencion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL - MsMantencionApplication
 *
 * Punto de entrada del microservicio ms-mantencion. Cuando ejecutamos
 * "mvn spring-boot:run" o el .jar empaquetado, la JVM busca este main()
 * y arranca todo el contexto de Spring Boot.
 *
 * QUE HACE EL MICROSERVICIO ms-mantencion:
 *  - Es el ORQUESTADOR mas complejo del sistema Viento Sur Energia.
 *  - Gestiona ordenes de mantencion (preventivas y correctivas) sobre
 *    los generadores eolicos/fotovoltaicos/hidroelectricos.
 *  - Aplica TRES reglas de negocio simultaneamente, cada una requiere
 *    consumir un microservicio distinto via WebClient:
 *
 *      R2 - Mantencion bloquea generacion:
 *           Al iniciar/activar una orden, marca el generador como
 *           FUERA_DE_SERVICIO (llama a ms-generadores). Al cerrar la
 *           orden, lo vuelve a OPERATIVO.
 *
 *      R3 - Repuesto obligatorio para correctivas:
 *           Si tipoMantencion=CORRECTIVA, llama a ms-inventario para
 *           reservar stock. Si stock=0, la orden queda en estado
 *           BLOQUEADA_POR_STOCK.
 *
 *      R5 - Tecnico certificado por tipo de planta:
 *           Antes de crear, valida con ms-tecnicos que el tecnico
 *           asignado este certificado y vigente para el tipoPlanta.
 *           Si no es elegible, lanza BusinessException 422.
 *
 * INTEGRACIONES (clientes WebClient):
 *  - ms-tecnicos    (puerto 8086) -> R5 elegibilidad
 *  - ms-inventario  (puerto 8087) -> R3 reservar stock
 *  - ms-generadores (puerto 8082) -> R2 cambio de estado
 *
 * PUERTO/PATH: 8085, /api/v1/mantenciones
 *
 * ANOTACION @SpringBootApplication:
 *  Combina tres anotaciones:
 *   - @Configuration: marca esta clase como portadora de @Bean.
 *   - @EnableAutoConfiguration: deja que Spring Boot configure beans
 *     automaticamente segun las dependencias del classpath.
 *   - @ComponentScan: escanea este paquete y subpaquetes en busca de
 *     @Controller, @Service, @Repository, @Component para registrarlos
 *     como beans del contenedor.
 */
@SpringBootApplication
public class MsMantencionApplication {
    /**
     * Metodo main estandar de Java: SpringApplication.run() arranca
     * el servidor embebido (Tomcat por defecto), inicializa el
     * contexto de Spring y deja el MS escuchando peticiones HTTP.
     */
    public static void main(String[] args) {
        SpringApplication.run(MsMantencionApplication.class, args);
    }
}
