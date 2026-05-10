package cl.duoc.vientosur.reportes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL DEL MICROSERVICIO ms-reportes (puerto 8091).
 *
 * QUE HACE ESTE MS:
 *  Es el microservicio de CONSOLIDACION REGULATORIA del sistema. Su trabajo
 *  es generar reportes (CEN, SEC, gerenciales) consumiendo datos desde
 *  TRES microservicios distintos via WebClient:
 *      - ms-telemetria  (lecturas de sensores)
 *      - ms-inyeccion   (inyecciones reportadas y MWh al CEN)
 *      - ms-contratos   (contratos vigentes con clientes)
 *
 *  El reporte resultante UNIFICA los 3 datasets en una sola respuesta JSON
 *  que se entrega a la autoridad regulatoria.
 *
 * POR QUE ES EL MS MAS VISIBLE PARA LA DEFENSA:
 *  Ningun MS individual tiene esta vista global. Solo este MS la construye
 *  consultando a los demas via HTTP. Esto demuestra de forma clara:
 *      - Comunicacion inter-microservicios.
 *      - Patron Orquestador / Aggregator.
 *      - Manejo gracioso de fallos (graceful degradation).
 *      - Composicion de datos distribuidos en una unica respuesta.
 *
 * @SpringBootApplication = combina @Configuration + @EnableAutoConfiguration
 * + @ComponentScan. Le dice a Spring que arranque la aplicacion, escanee el
 * paquete y configure automaticamente los beans (web, security, etc.).
 *
 * SpringApplication.run(...) lanza el servidor embebido (Tomcat por defecto),
 * carga el contexto de Spring y deja el MS escuchando peticiones HTTP.
 */
@SpringBootApplication
public class MsReportesApplication {
    // Punto de entrada estandar de cualquier aplicacion Spring Boot.
    public static void main(String[] args) { SpringApplication.run(MsReportesApplication.class, args); }
}
