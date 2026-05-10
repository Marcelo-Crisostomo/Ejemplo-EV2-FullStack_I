package cl.duoc.vientosur.alertas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL - MsAlertasApplication
 *
 * Punto de entrada del microservicio ms-alertas (puerto 8084).
 *
 * RESPONSABILIDAD DEL MS:
 *  - Gestionar las alarmas y anomalias del sistema (apertura, seguimiento
 *    y cierre).
 *  - Recibe alertas creadas por ms-telemetria cuando detecta DATOS_FALTANTES,
 *    y tambien por otros MS / operadores cuando se detectan situaciones
 *    operativas como VOLTAJE_BAJO o FRECUENCIA_FUERA_RANGO.
 *  - Forma parte del ecosistema "Viento Sur Energia" siguiendo el patron
 *    de microservicios.
 *
 * ANOTACION @SpringBootApplication:
 *  - Es un meta-anotacion que combina:
 *      @Configuration         (marca la clase como fuente de beans)
 *      @EnableAutoConfiguration (Spring configura beans automaticamente
 *                               segun las dependencias del classpath)
 *      @ComponentScan         (busca componentes - @Service, @Controller,
 *                               @Repository - dentro del paquete y subpaquetes)
 *  - Por convencion debe ubicarse en el paquete RAIZ del proyecto, asi
 *    todos los demas paquetes son escaneados.
 *
 * SpringApplication.run:
 *  - Arranca el contexto de Spring, levanta el servidor embebido (Tomcat
 *    en el puerto 8084) y deja el MS listo para recibir peticiones HTTP.
 */
@SpringBootApplication
public class MsAlertasApplication {
    public static void main(String[] args) {
        // Punto de arranque: bootstrap completo del MS.
        SpringApplication.run(MsAlertasApplication.class, args);
    }
}
