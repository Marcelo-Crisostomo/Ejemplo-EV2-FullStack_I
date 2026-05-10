package cl.duoc.vientosur.inyeccion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL DEL MICROSERVICIO ms-inyeccion
 *
 * QUE HACE ESTE MICROSERVICIO:
 *  - Registra las INYECCIONES de energia (MWh) que las plantas de Viento Sur
 *    Energia entregan al CEN (Coordinador Electrico Nacional). El CEN es el
 *    organismo que coordina la operacion del sistema electrico chileno.
 *  - Cada inyeccion guarda: que generador la produjo, en que planta, en que
 *    fecha, periodo (YYYY-MM), MWh inyectados y estado de reporte.
 *  - Permite REPORTAR la inyeccion al CEN via PATCH /reportar-cen, que cambia
 *    el estado de PENDIENTE a REPORTADO_CEN.
 *  - Antes de aceptar una inyeccion, valida via WebClient con ms-telemetria
 *    que el generador tenga lecturas validas (regla R1 de telemetria).
 *  - Expone endpoints REST bajo /api/v1/inyecciones en el puerto 8089.
 *
 * QUE ES @SpringBootApplication:
 *  - Meta-anotacion que combina:
 *      1) @Configuration -> esta clase puede definir beans (@Bean).
 *      2) @EnableAutoConfiguration -> Spring Boot configura automaticamente
 *         Tomcat embebido, MVC, Jackson, validacion, WebClient, etc.
 *      3) @ComponentScan -> escanea sub-paquetes para detectar componentes.
 *  - Por convencion va en el paquete raiz para que el escaneo encuentre todo.
 *
 * COMO ARRANCA:
 *  - SpringApplication.run(...) crea el ApplicationContext, registra los beans
 *    (incluyendo el WebClient hacia ms-telemetria), levanta el servidor HTTP
 *    y deja el MS escuchando peticiones en el puerto 8089.
 *
 * ARQUITECTURA DE MICROSERVICIOS:
 *  - Cada MS es un proceso Java independiente con su propio puerto.
 *  - Tiene su propia "BD" (en este proyecto, en memoria).
 *  - Se comunica con otros MS solo via HTTP (REST + JSON).
 *  - ms-inyeccion CONSUME a ms-telemetria via WebClient para validar lecturas.
 */
@SpringBootApplication
public class MsInyeccionApplication {
    /**
     * Punto de entrada del MS. La JVM ejecuta este metodo y Spring Boot
     * se encarga del bootstrap completo.
     */
    public static void main(String[] args) { SpringApplication.run(MsInyeccionApplication.class, args); }
}
