package cl.duoc.vientosur.mantencion.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * CLIENT - InventarioClient (REGLA DE NEGOCIO R3)
 *
 * Es el "puente" entre ms-mantencion y ms-inventario. Su unica
 * responsabilidad es traducir la operacion del dominio "reservame
 * X unidades de este componente para una mantencion correctiva" en
 * una llamada HTTP al ms-inventario.
 *
 * REGLA DE NEGOCIO R3 - REPUESTO OBLIGATORIO PARA CORRECTIVAS:
 *  Una mantencion CORRECTIVA implica reparar una falla, lo que
 *  requiere un repuesto fisico. Por eso el sistema reserva el stock
 *  ANTES de programar el trabajo.
 *  - Si stock disponible >= cantidad solicitada: el componente queda
 *    reservado y la orden nace en estado ACTIVA.
 *  - Si stock < cantidad: ms-inventario responde {disponible: false}
 *    y tipicamente genera automaticamente una SolicitudCompra. La
 *    orden de mantencion queda en estado BLOQUEADA_POR_STOCK
 *    (estado terminal a la espera de reposicion de stock).
 *
 * ENDPOINT INVOCADO:
 *  POST /api/v1/inventario/reservar
 *      ?codigoComponente={codigo}&cantidad={cantidad}
 *
 *  Notar que los datos viajan como QUERY PARAMS (no como JSON body)
 *  porque ms-inventario expone esa firma. Otra opcion habria sido
 *  pasar un body JSON; la decision es del contrato definido por
 *  ms-inventario.
 *
 * RESPUESTA ESPERADA (Map JSON):
 *  {
 *    "disponible": true|false,
 *    "stockActual": 5,
 *    "reservado": 2
 *  }
 *
 * PATRON: CLIENTE HTTP (igual que TecnicosClient).
 *
 * USO DE .block(): igual que TecnicosClient. El Service necesita la
 * respuesta sincrona porque el flujo de creacion de orden es
 * secuencial (R5 -> R3 -> R2).
 *
 * MANEJO DE ERRORES: si ms-inventario no responde, devolvemos null
 * y el Service lanza BusinessException 422. "Fallar elegante".
 */
@Component
public class InventarioClient {

    private static final Logger log = LoggerFactory.getLogger(InventarioClient.class);

    private final WebClient inventarioWebClient;

    // Inyeccion por constructor del bean inventarioWebClient definido
    // en WebClientConfig (URL = http://localhost:8087 por defecto).
    public InventarioClient(WebClient inventarioWebClient) { this.inventarioWebClient = inventarioWebClient; }

    /**
     * Reserva stock del componente en ms-inventario. Es el corazon
     * de la regla R3.
     *
     * @param codigoComponente codigo identificador del repuesto.
     * @param cantidad         unidades requeridas.
     * @return Map con {disponible: bool, stockActual: int} o null si
     *         ms-inventario no responde.
     *
     * BUILDER DE URI CON QUERY PARAMS:
     *  - Usamos uri(uri -> uri.path(...).queryParam(...).build()) en
     *    vez de un string concatenado para que Spring escape
     *    correctamente caracteres especiales del codigo.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> reservarStock(String codigoComponente, Integer cantidad) {
        try {
            log.info("WebClient -> ms-inventario POST /api/v1/inventario/reservar codigo={} cant={}", codigoComponente, cantidad);
            return inventarioWebClient.post()
                    .uri(uri -> uri.path("/api/v1/inventario/reservar")
                            .queryParam("codigoComponente", codigoComponente)
                            .queryParam("cantidad", cantidad).build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception ex) {
            // Cualquier error (timeout, conexion, 4xx/5xx) -> null.
            // El Service tratara null como "ms-inventario no disponible"
            // y lanzara BusinessException -> 422.
            log.error("Error consumiendo ms-inventario: {}", ex.getMessage());
            return null;
        }
    }
}
