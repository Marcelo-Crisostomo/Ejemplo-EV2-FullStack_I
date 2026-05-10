package cl.duoc.vientosur.telemetria.service;

import cl.duoc.vientosur.telemetria.client.AlertasClient;
import cl.duoc.vientosur.telemetria.client.GeneradoresClient;
import cl.duoc.vientosur.telemetria.dto.LecturaDto;
import cl.duoc.vientosur.telemetria.exception.BusinessException;
import cl.duoc.vientosur.telemetria.exception.ResourceNotFoundException;
import cl.duoc.vientosur.telemetria.model.Lectura;
import cl.duoc.vientosur.telemetria.repository.LecturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE - TelemetriaService
 *
 * Capa de LOGICA DE NEGOCIO. Orquesta el repositorio local y los clientes
 * HTTP hacia otros microservicios.
 *
 * RESPONSABILIDADES PRINCIPALES:
 *  - Registrar lecturas validando que el generador exista (consulta a
 *    ms-generadores via WebClient antes de aceptar la lectura).
 *  - Implementar la REGLA DE NEGOCIO R1: telemetria obligatoria cada
 *    15 minutos. Si en un rango se detectan bloques sin lectura, este
 *    servicio dispara dos efectos colaterales hacia otros MS:
 *      1) Emite una alerta de severidad ALTA via ms-alertas.
 *      2) Marca el generador como INCOMUNICACION via ms-generadores.
 *
 * POR QUE EL SERVICE COMUNICA CON OTROS MS Y NO EL CONTROLLER:
 *  - El controller es solo "puerta de entrada HTTP". No debe saber con
 *    cuantos MS hay que coordinar.
 *  - Cualquier coordinacion entre MS es logica de negocio -> vive en el
 *    Service. Asi, si manana cambia el contrato (por ejemplo se mueve
 *    a colas en lugar de HTTP), solo se modifican los Clients y el Service.
 *
 * INYECCION POR CONSTRUCTOR:
 *  - Spring detecta los parametros y resuelve los beans automaticamente.
 *  - Permite declarar todo como final (inmutable) y facilita los tests
 *    unitarios (puedes pasar mocks).
 */
@Service
public class TelemetriaService {

    private static final Logger log = LoggerFactory.getLogger(TelemetriaService.class);

    private final LecturaRepository repository;
    // Cliente HTTP hacia ms-generadores: validar existencia y marcar estado.
    private final GeneradoresClient generadoresClient;
    // Cliente HTTP hacia ms-alertas: disparar alertas cuando R1 se viola.
    private final AlertasClient alertasClient;

    public TelemetriaService(LecturaRepository repository,
                             GeneradoresClient generadoresClient,
                             AlertasClient alertasClient) {
        this.repository = repository;
        this.generadoresClient = generadoresClient;
        this.alertasClient = alertasClient;
    }

    /** Lista todas las lecturas almacenadas. */
    public List<Lectura> listar() { return repository.findAll(); }

    /**
     * Obtiene una lectura por id. Si no existe lanza ResourceNotFoundException
     * (HTTP 404 via GlobalExceptionHandler).
     */
    public Lectura obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lectura no encontrada id=" + id));
    }

    /** Filtra todas las lecturas de un generador especifico. */
    public List<Lectura> listarPorGenerador(Long generadorId) {
        return repository.findByGeneradorId(generadorId);
    }

    /**
     * Registra una nueva lectura.
     *
     * COMUNICACION INTER-MS: antes de aceptar la lectura, este metodo
     * consulta a ms-generadores via WebClient para verificar que el
     * generador realmente existe en el sistema. Esto evita lecturas
     * "huerfanas" apuntando a ids invalidos.
     *
     * Si el generador esta FUERA_DE_SERVICIO, no se rechaza (puede ser
     * util para auditoria), pero se loguea como advertencia.
     */
    public Lectura registrar(LecturaDto dto) {
        log.info("Registrando lectura generador={} timestamp={} potencia={}MW",
                dto.getGeneradorId(), dto.getTimestamp(), dto.getPotenciaMw());

        // Llamada inter-MS: validamos que el generador exista en ms-generadores.
        Map<String, Object> generador = generadoresClient.obtenerGenerador(dto.getGeneradorId());
        if (generador == null || generador.containsKey("error")) {
            // Lanzar BusinessException -> 422 Unprocessable Entity al cliente.
            throw new BusinessException("Generador id=" + dto.getGeneradorId() + " no existe");
        }
        if ("FUERA_DE_SERVICIO".equals(generador.get("estado"))) {
            log.warn("Lectura registrada para generador FUERA_DE_SERVICIO id={}", dto.getGeneradorId());
        }

        // Mapeo manual DTO -> Model. Si estadoSensor no viene, asumimos "OK".
        Lectura l = new Lectura(null, dto.getGeneradorId(), dto.getTimestamp(),
                dto.getPotenciaMw(), dto.getVoltaje(), dto.getCorriente(),
                dto.getFrecuenciaHz(),
                dto.getEstadoSensor() != null ? dto.getEstadoSensor() : "OK");
        return repository.save(l);
    }

    /** Elimina una lectura. Si no existe, lanza 404. */
    public void eliminar(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Lectura no encontrada id=" + id);
        repository.deleteById(id);
    }

    /**
     * REGLA R1 - VERIFICACION DE CONTINUIDAD DE TELEMETRIA
     *
     * Esta es la regla mas importante del MS. Verifica que un generador
     * haya enviado lecturas en cada bloque de 15 minutos dentro de un
     * rango de tiempo. Si se detectan bloques vacios:
     *  1. Emite una alerta de severidad ALTA en ms-alertas.
     *  2. Marca el generador como INCOMUNICACION en ms-generadores.
     *
     * ALGORITMO:
     *  - Recorre el rango [desde, hasta] con un puntero que avanza de 15
     *    en 15 minutos.
     *  - Por cada bloque, verifica si hay al menos una lectura cuyo
     *    timestamp caiga dentro del bloque [puntero, puntero+15min).
     *  - Si el bloque esta vacio, lo agrega a la lista bloquesFaltantes.
     *  - Al final, si hay al menos un bloque vacio, dispara los efectos
     *    colaterales (alerta + cambio de estado del generador).
     *
     * COORDINACION INTER-MS:
     *  - alertasClient.emitirAlerta(...) -> POST a ms-alertas.
     *  - generadoresClient.marcarIncomunicacion(...) -> PATCH a ms-generadores.
     * Ambas llamadas son sincronizadas con .block() (ver clases Client).
     *
     * RESPUESTA: un Map con resumen tecnico (totalBloques, lecturasRegistradas,
     * bloquesFaltantes y un flag alertaGenerada). Util para que un dashboard
     * de operacion pueda mostrar el estado de continuidad.
     */
    public Map<String, Object> verificarContinuidad(Long generadorId, LocalDateTime desde, LocalDateTime hasta) {
        log.info("Verificando continuidad telemetria gen={} desde={} hasta={}", generadorId, desde, hasta);
        // Traemos todas las lecturas existentes en el rango para no consultarlas
        // bloque por bloque (mas eficiente).
        List<Lectura> lecturas = repository.findByGeneradorIdAndTimestampBetween(generadorId, desde, hasta);
        List<String> bloquesFaltantes = new ArrayList<>();

        // Puntero que avanza en bloques de 15 minutos.
        LocalDateTime puntero = desde;
        while (puntero.isBefore(hasta)) {
            LocalDateTime fin = puntero.plusMinutes(15);
            // Variables finales necesarias para usar dentro del lambda.
            final LocalDateTime ini = puntero;
            // Verificamos si hay al menos una lectura en el bloque [ini, fin).
            boolean tieneLectura = lecturas.stream()
                    .anyMatch(l -> !l.getTimestamp().isBefore(ini) && l.getTimestamp().isBefore(fin));
            if (!tieneLectura) bloquesFaltantes.add(ini.toString() + " a " + fin.toString());
            puntero = fin;
        }

        // Construimos la respuesta resumen.
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("generadorId", generadorId);
        resultado.put("totalBloques", Duration.between(desde, hasta).toMinutes() / 15);
        resultado.put("lecturasRegistradas", lecturas.size());
        resultado.put("bloquesFaltantes", bloquesFaltantes);

        // Si hay bloques vacios -> R1 violada -> efectos colaterales en otros MS.
        if (!bloquesFaltantes.isEmpty()) {
            log.warn("R1 violada: gen={} tiene {} bloques sin lectura", generadorId, bloquesFaltantes.size());
            // Llamada HTTP a ms-alertas para crear la alerta.
            alertasClient.emitirAlerta(generadorId, "DATOS_FALTANTES",
                    "Faltan " + bloquesFaltantes.size() + " bloques de telemetria",
                    "ALTA");
            // Llamada HTTP a ms-generadores para cambiar el estado del generador.
            generadoresClient.marcarIncomunicacion(generadorId);
            resultado.put("alertaGenerada", true);
        } else {
            resultado.put("alertaGenerada", false);
        }
        return resultado;
    }
}
