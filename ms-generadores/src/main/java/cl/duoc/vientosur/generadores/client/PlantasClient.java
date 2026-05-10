package cl.duoc.vientosur.generadores.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

/**
 * CLIENT - PlantasClient
 *
 * Es el "puente" entre ms-generadores y ms-plantas. Su responsabilidad
 * unica es traducir una operacion del dominio ("dame la planta X") en
 * una llamada HTTP al ms-plantas y devolver el resultado al Service.
 *
 * PATRON: CLIENTE HTTP (Service Client / API Client)
 *  - Encapsula todo lo relacionado a la comunicacion remota: URLs,
 *    serializacion, headers, manejo de errores HTTP, timeouts.
 *  - El Service que lo usa NO sabe que es HTTP, ni JSON, ni que MS hay
 *    al otro lado: simplemente "le pregunta al cliente" y obtiene un Map.
 *  - Esto facilita los tests (se puede mockear este cliente) y permite
 *    cambiar el transporte (REST -> gRPC -> mensajeria) sin tocar el
 *    Service.
 *
 * ANOTACION @Component:
 *  - Generico para "Spring, instancia esta clase y registrala como bean".
 *  - Equivalente a @Service pero semanticamente decimos "esto no es
 *    logica de negocio, es infraestructura de comunicacion".
 *
 * INYECCION DEL WebClient:
 *  - Recibe el bean "plantasWebClient" definido en WebClientConfig.
 *  - Como Spring tiene un solo bean de tipo WebClient, lo encuentra
 *    por tipo. Si tuvieramos varios, podriamos usar @Qualifier.
 *
 * USO DE .block():
 *  - WebClient es ASINCRONO por naturaleza: devuelve un Mono<T>.
 *  - .block() convierte la operacion a SINCRONA (espera el resultado).
 *  - Aqui lo usamos porque el Service necesita la respuesta antes de
 *    continuar (no podemos crear el generador sin saber si la planta
 *    existe). Para un escenario reactivo puro, devolveriamos Mono<Map>.
 *
 * MANEJO DE ERRORES:
 *  - WebClientResponseException: el servidor remoto respondio, pero con
 *    un codigo de error (4xx o 5xx). Por ejemplo: 404 si la planta no
 *    existe, 403 si la auth falla, 500 si ms-plantas tiene un bug.
 *  - Exception generico: errores de red (DNS, conexion rechazada, timeout).
 *  - En ambos casos NO propagamos la excepcion: devolvemos un Map con
 *    la clave "error". Asi el Service decide que hacer (en este MS,
 *    transformarlo en BusinessException -> HTTP 422 al cliente final).
 *  - Esto se llama "FALLAR ELEGANTE": no rompemos al usuario por un
 *    problema en otro MS; le damos un mensaje claro.
 */
@Component
public class PlantasClient {

    private static final Logger log = LoggerFactory.getLogger(PlantasClient.class);

    private final WebClient plantasWebClient;

    // Inyeccion por constructor del WebClient configurado en WebClientConfig.
    public PlantasClient(WebClient plantasWebClient) {
        this.plantasWebClient = plantasWebClient;
    }

    /**
     * Llama a GET http://ms-plantas/api/v1/plantas/{plantaId}.
     *
     * RETORNO:
     *  - Map<String, Object> con los campos de la planta (id, nombre,
     *    region, etc.) cuando todo va bien.
     *  - Map con clave "error" cuando ms-plantas no esta disponible o
     *    devuelve un codigo de error.
     *
     * POR QUE Map Y NO UN POJO PlantaDto LOCAL:
     *  - Por simplicidad academica: nos evita duplicar la clase Planta
     *    en este MS solo para deserializar.
     *  - En produccion, sin embargo, lo correcto es definir un
     *    PlantaResponseDto propio aqui (en el "client" de ms-generadores)
     *    para tener un CONTRATO explicito y desacoplarse del modelo del
     *    otro MS.
     *
     * @SuppressWarnings("unchecked"):
     *  - bodyToMono(Map.class) devuelve Mono<Map> sin generics, lo que
     *    el compilador marca como warning. Lo silenciamos porque en
     *    runtime el contenido siempre sera String -> Object (es JSON).
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerPlanta(Long plantaId) {
        try {
            log.info("WebClient -> ms-plantas GET /api/v1/plantas/{}", plantaId);
            return plantasWebClient.get()
                    // .uri con placeholder: Spring sustituye {id} por el valor
                    // de plantaId encodeandolo de forma segura.
                    .uri("/api/v1/plantas/{id}", plantaId)
                    .retrieve()             // dispara la peticion y prepara el manejo de la respuesta.
                    .bodyToMono(Map.class)  // convierte el body JSON en Map<String,Object>.
                    .block();               // ejecucion sincrona: espera la respuesta antes de continuar.
        } catch (WebClientResponseException ex) {
            // El servidor respondio pero con error 4xx o 5xx.
            // Caso tipico: 404 cuando la planta no existe.
            log.warn("ms-plantas respondio {}: {}", ex.getStatusCode(), ex.getMessage());
            return Map.of("error", "Planta no disponible", "status", ex.getStatusCode().value());
        } catch (Exception ex) {
            // Errores de transporte: timeout, conexion rechazada, DNS, etc.
            // Es decir, el ms-plantas ni siquiera respondio.
            log.error("Error consumiendo ms-plantas: {}", ex.getMessage());
            return Map.of("error", "Servicio de plantas no disponible");
        }
    }
}
