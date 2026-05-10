package cl.duoc.vientosur.inventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASE PRINCIPAL DEL MICROSERVICIO ms-inventario
 *
 * Este es el PUNTO DE ENTRADA del MS. Cuando ejecutamos
 * "mvn spring-boot:run" o "java -jar ms-inventario.jar", el JVM busca
 * el metodo main() de esta clase y arranca el contexto de Spring Boot.
 *
 * RESPONSABILIDAD DEL MS:
 *  - Gestionar el catalogo de COMPONENTES/REPUESTOS de las plantas
 *    (aspas, inversores, sensores, rodetes, etc.) y su stock.
 *  - Procesar SOLICITUDES DE COMPRA automaticas cuando un componente
 *    queda sin stock.
 *  - Implementar la REGLA R3: para una mantencion correctiva debe haber
 *    repuesto disponible. El endpoint POST /reservar es la pieza clave:
 *    si hay stock se descuenta y se devuelve "disponible:true"; si no,
 *    se genera una SolicitudCompra y se devuelve "disponible:false" con
 *    el id de la solicitud generada.
 *
 * UBICACION EN LA ARQUITECTURA DE MICROSERVICIOS:
 *  - Puerto: 8087
 *  - Path base: /api/v1/inventario
 *  - Es CONSUMIDO por ms-mantencion (que llama a POST /reservar antes de
 *    autorizar una mantencion correctiva).
 *
 * ANOTACION @SpringBootApplication:
 *  - Combina @Configuration + @EnableAutoConfiguration + @ComponentScan.
 *  - El ComponentScan escanea este paquete y subpaquetes en busca de
 *    @RestController, @Service, @Repository, @Component, @Configuration.
 *  - El AutoConfiguration levanta Tomcat embebido, Jackson, Validation,
 *    Spring Security, etc., sin tener que configurarlos a mano.
 *
 * POR QUE UN MICROSERVICIO INDEPENDIENTE PARA INVENTARIO:
 *  - El inventario es un dominio claro y autonomo (componentes, stock,
 *    proveedores) que evoluciona a su ritmo.
 *  - Si manana lo conectamos a un ERP externo (SAP, Oracle), solo cambia
 *    este MS sin afectar a generadores, telemetria o mantencion.
 *  - Si este MS se cae, el resto del sistema sigue operativo: solo se
 *    bloquearan las mantenciones que requieran reservar repuestos.
 */
@SpringBootApplication
public class MsInventarioApplication {
    public static void main(String[] args) {
        // SpringApplication.run() inicia todo el contexto: levanta Tomcat
        // embebido, crea los beans (controllers, services, repositories)
        // e inyecta sus dependencias automaticamente.
        SpringApplication.run(MsInventarioApplication.class, args);
    }
}
