package cl.duoc.vientosur.tecnicos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL - MsTecnicosApplication
 *
 * Punto de entrada del microservicio ms-tecnicos (puerto 8086).
 *
 * RESPONSABILIDAD DEL MS:
 *  - Gestionar la informacion de los TECNICOS certificados de la empresa.
 *  - Validar la elegibilidad de un tecnico para realizar mantencion sobre
 *    una planta segun su tipo (EOLICA, FOTOVOLTAICA, HIDROELECTRICA).
 *  - Implementa la regla de negocio R5 del proyecto:
 *      "Un tecnico solo puede ser asignado a una mantencion si posee
 *       certificacion vigente para el tipo de planta donde se realizara."
 *  - Expone endpoints publicos /elegibilidad/{tipo} y /certificacion-vigente
 *    que ms-mantencion consume via WebClient para aplicar R5 antes de
 *    asignar tecnicos.
 *
 * @SpringBootApplication combina:
 *  - @Configuration         (la clase puede definir beans).
 *  - @EnableAutoConfiguration (Spring autoconfigura segun dependencias).
 *  - @ComponentScan         (escanea componentes desde este paquete raiz).
 *
 * Por convencion debe ubicarse en el paquete RAIZ del proyecto, asi
 * Spring escanea automaticamente todos los subpaquetes (controller,
 * service, repository, etc.).
 */
@SpringBootApplication
public class MsTecnicosApplication {
    public static void main(String[] args) {
        // Bootstrap completo: contexto Spring + Tomcat embebido en puerto 8086.
        SpringApplication.run(MsTecnicosApplication.class, args);
    }
}
