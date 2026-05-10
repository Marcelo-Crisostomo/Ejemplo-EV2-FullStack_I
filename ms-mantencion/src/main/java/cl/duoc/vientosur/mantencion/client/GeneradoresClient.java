package cl.duoc.vientosur.mantencion.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * CLIENT - GeneradoresClient (REGLA DE NEGOCIO R2)
 *
 * Es el "puente" entre ms-mantencion y ms-generadores. Su unica
 * responsabilidad es traducir la operacion del dominio "cambia el
 * estado de este generador" en una llamada HTTP al ms-generadores.
 *
 * REGLA DE NEGOCIO R2 - MANTENCION BLOQUEA GENERACION:
 *  Mientras un generador esta en mantencion (orden ACTIVA o
 *  EN_EJECUCION), no debe estar produciendo energia. Por eso:
 *   - Al CREAR/INICIAR una orden, el MantencionService llama a este
 *     client con nuevoEstado="FUERA_DE_SERVICIO" para apagar el
 *     generador.
 *   - Al CERRAR la orden, llama con nuevoEstado="OPERATIVO" para
 *     re-habilitarlo y que vuelva a generar energia.
 *
 * Esta regla es la que garantiza la SEGURIDAD OPERACIONAL: ningun
 * tecnico debe trabajar sobre un equipo que sigue produciendo.
 *
 * ENDPOINT INVOCADO:
 *  PATCH /api/v1/generadores/{generadorId}/estado?estado={nuevoEstado}
 *
 *  Usamos PATCH (no PUT) porque modificamos parcialmente la entidad
 *  Generador (solo el campo estado). El nuevo estado viaja como
 *  query param siguiendo el contrato definido por ms-generadores.
 *
 * RESPUESTA: el endpoint no devuelve body (204 No Content tipico).
 *  Por eso aqui usamos bodyToMono(Void.class).
 *
 * PATRON: CLIENTE HTTP (igual que TecnicosClient e InventarioClient).
 *
 * ANOTACION @Component:
 *  - Generico para "Spring, instancia esta clase y registrala como bean".
 *  - Equivalente a @Service pero semanticamente decimos: "esto no es
 *    logica de negocio, es infraestructura de comunicacion".
 *
 * USO DE .block():
 *  - WebClient es ASINCRONO: devuelve Mono<T>.
 *  - .block() convierte la operacion a SINCRONA (espera el resultado).
 *  - Aqui lo usamos para que el Service no continue hasta que el
 *    cambio de estado se confirme en ms-generadores.
 *
 * MANEJO DE ERRORES (DIFERENTE A LOS OTROS CLIENTS):
 *  - Aqui NO devolvemos null ni lanzamos excepcion: solo logueamos
 *    como WARN y seguimos.
 *  - Por que? Porque R2 es un EFECTO COLATERAL del flujo principal,
 *    no una validacion bloqueante:
 *      * Si ms-generadores no responde al crear la orden, la orden
 *        igual se crea (no perdemos la trazabilidad de la mantencion
 *        programada).
 *      * Si ms-generadores no responde al cerrar, la orden igual
 *        queda CERRADA en nuestros datos.
 *      * Tipicamente operacion compensa esto manualmente o con un
 *        proceso de reintentos.
 *  - Esta es una decision de diseno: priorizamos la disponibilidad
 *    del MS de mantencion sobre la consistencia inmediata con
 *    ms-generadores. En produccion se podria reforzar con un
 *    outbox/retry pattern.
 */
@Component
public class GeneradoresClient {

    private static final Logger log = LoggerFactory.getLogger(GeneradoresClient.class);

    private final WebClient generadoresWebClient;

    // Inyeccion por constructor del bean generadoresWebClient definido
    // en WebClientConfig (URL = http://localhost:8082 por defecto).
    public GeneradoresClient(WebClient generadoresWebClient) { this.generadoresWebClient = generadoresWebClient; }

    /**
     * Cambia el estado del generador via PATCH a ms-generadores. Es el
     * corazon de la regla R2.
     *
     * @param generadorId  id del generador a modificar.
     * @param nuevoEstado  "FUERA_DE_SERVICIO" (al iniciar mantencion)
     *                     o "OPERATIVO" (al cerrar la mantencion).
     *
     * Es una operacion IDEMPOTENTE: si el generador ya estaba en el
     * estado solicitado, llamar de nuevo no rompe nada. Esto es util
     * porque MantencionService.iniciar() puede llamar con
     * FUERA_DE_SERVICIO incluso si ya quedo bloqueado en crear().
     */
    public void cambiarEstado(Long generadorId, String nuevoEstado) {
        try {
            log.info("WebClient -> ms-generadores PATCH estado={} id={}", nuevoEstado, generadorId);
            generadoresWebClient.patch()
                    // Builder de URI con placeholder para el id y queryParam
                    // para el nuevo estado. Spring se encarga de codificar
                    // los caracteres especiales de forma segura.
                    .uri(uri -> uri.path("/api/v1/generadores/{id}/estado")
                            .queryParam("estado", nuevoEstado).build(generadorId))
                    .retrieve()
                    // bodyToMono(Void.class) porque el endpoint responde
                    // sin body (tipicamente 204 No Content).
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception ex) {
            // A diferencia de TecnicosClient e InventarioClient, aqui
            // NO retornamos null ni lanzamos: solo logueamos. R2 es un
            // efecto colateral; no debe abortar el flujo principal de
            // creacion/cierre de la orden de mantencion.
            log.warn("No se pudo cambiar estado del generador {}: {}", generadorId, ex.getMessage());
        }
    }
}
