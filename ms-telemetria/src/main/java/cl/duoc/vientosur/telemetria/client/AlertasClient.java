package cl.duoc.vientosur.telemetria.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * CLIENT - AlertasClient
 *
 * Cliente HTTP que encapsula la comunicacion con ms-alertas (puerto 8084).
 *
 * RAZON DE EXISTIR:
 *  - Cuando la regla R1 detecta bloques de telemetria faltantes, debemos
 *    crear una alerta para que el equipo de operacion lo vea.
 *  - En lugar de duplicar logica WebClient en el Service, encapsulamos esa
 *    interaccion aqui. Asi el Service solo dice: "alertasClient.emitirAlerta(...)".
 *
 * PATRON "CLIENTE HTTP":
 *  - Esta clase representa, desde el consumidor, la API publica de ms-alertas.
 *  - Si manana ms-alertas cambia su contrato (ej: agrega un campo, cambia
 *    el path), solo se modifica este Client.
 *
 * RELACION CON WebClientConfig:
 *  - WebClientConfig provee el bean "alertasWebClient" con baseUrl
 *    http://localhost:8084 y autenticacion preconfigurada.
 *
 * MANEJO DE ERRORES:
 *  - Si ms-alertas esta caido o tarda demasiado, capturamos la excepcion
 *    y solo logueamos un error. NO propagamos la falla al Service.
 *  - Esta decision evita que la verificacion de continuidad (R1) falle
 *    completa solo porque el MS de alertas no este disponible.
 *  - En un sistema de produccion mas robusto se usaria una cola (Kafka,
 *    RabbitMQ) o un patron retry/circuit-breaker (Resilience4j).
 */
@Component
public class AlertasClient {

    private static final Logger log = LoggerFactory.getLogger(AlertasClient.class);

    // WebClient apuntando a http://localhost:8084 (ms-alertas), creado en WebClientConfig.
    private final WebClient alertasWebClient;

    public AlertasClient(WebClient alertasWebClient) {
        this.alertasWebClient = alertasWebClient;
    }

    /**
     * POST /api/v1/alertas en ms-alertas.
     *
     * Construye el body como Map<String, Object>, lo envia al MS de
     * alertas y bloquea esperando la respuesta. Usamos Map en vez de un
     * DTO tipado para mantener bajo acoplamiento entre MS: nuestro lado
     * solo necesita saber 4 campos (generadorId, tipo, descripcion,
     * severidad).
     *
     * PARAMETROS:
     *  - generadorId: que generador motivo la alerta.
     *  - tipo: categoria de la alerta (ej: "DATOS_FALTANTES").
     *  - descripcion: texto legible para el operador.
     *  - severidad: BAJA | MEDIA | ALTA | CRITICA (lo define ms-alertas).
     *
     * EFECTO COLATERAL DESEADO:
     *  - El MS ms-alertas crea el registro y lo expone en su propio API.
     *  - El dashboard de operacion lo veria al refrescar la lista de alertas.
     */
    public void emitirAlerta(Long generadorId, String tipo, String descripcion, String severidad) {
        try {
            // Map.of(...) crea un mapa inmutable con los 4 campos del payload.
            Map<String, Object> body = Map.of(
                    "generadorId", generadorId,
                    "tipo", tipo,
                    "descripcion", descripcion,
                    "severidad", severidad
            );
            log.info("WebClient -> ms-alertas POST /api/v1/alertas tipo={} gen={}", tipo, generadorId);
            alertasWebClient.post()
                    .uri("/api/v1/alertas")
                    // bodyValue: serializa el Map a JSON y lo manda como body.
                    .bodyValue(body)
                    .retrieve()
                    // No nos interesa el cuerpo de respuesta (solo confirmacion).
                    .bodyToMono(Void.class)
                    // Bloqueamos esperando la respuesta para integrarnos en el flujo sincrono del Service.
                    .block();
        } catch (Exception ex) {
            // Si el MS de alertas no responde, NO rompemos R1. Solo logueamos.
            log.error("No se pudo emitir alerta a ms-alertas: {}", ex.getMessage());
        }
    }
}
