<div align="center">

# 🌬️ VientoSur Energía — Sistema de Microservicios

### Caso 11 · DSY1103 Desarrollo FullStack 1 · DuocUC Puerto Montt 2025

<p>
  <img src="https://img.shields.io/badge/Java-17-007396?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3.3.5"/>
  <img src="https://img.shields.io/badge/Spring_Security-6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Spring Security 6"/>
  <img src="https://img.shields.io/badge/Maven-3.9+-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven 3.9+"/>
  <img src="https://img.shields.io/badge/WebFlux-WebClient-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="WebFlux WebClient"/>
</p>
<p>
  <img src="https://img.shields.io/badge/PostgreSQL-Cloud_InsForge-336791?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL Cloud"/>
  <img src="https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8"/>
  <img src="https://img.shields.io/badge/H2_Database-In--Memory_%26_File-1F8ACB?style=for-the-badge&logo=h2&logoColor=white" alt="H2 Database"/>
  <img src="https://img.shields.io/badge/JPA-Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white" alt="JPA Hibernate"/>
  <img src="https://img.shields.io/badge/Postman-10+-FF6C37?style=for-the-badge&logo=postman&logoColor=white" alt="Postman"/>
</p>
<p>
  <img src="https://img.shields.io/badge/Microservicios-11-1976d2?style=flat-square" alt="11 microservicios"/>
  <img src="https://img.shields.io/badge/Reglas_de_negocio-R1--R5-success?style=flat-square" alt="R1-R5"/>
  <img src="https://img.shields.io/badge/Polyglot_Persistence-4_motores-blueviolet?style=flat-square" alt="Polyglot Persistence"/>
  <img src="https://img.shields.io/badge/Patrón-CSR-yellow?style=flat-square" alt="Patrón CSR"/>
  <img src="https://img.shields.io/badge/Licencia-Académica-lightgrey?style=flat-square" alt="Licencia Académica"/>
</p>

</div>

> **Caso 11 — Industria de Energías Renovables — Patagonia Chilena**
> Proyecto académico desarrollado para la **Evaluación Parcial 2** del ramo
> **DSY1103 - Desarrollo FullStack 1** (DuocUC Puerto Montt, 2025).

Sistema completo de **11 microservicios** Spring Boot que digitaliza la
operación de una empresa de generación eléctrica con energías renovables
no convencionales (eólica, fotovoltaica e hidráulica de pasada). Cubre
gestión de plantas, generadores, telemetría, mantención, inventario,
técnicos certificados, contratos PPA, inyección al CEN, facturación y
reportes regulatorios.

---

## 🛠️ Tecnologías utilizadas

<p align="center">
  <a href="https://skillicons.dev" title="Tecnologías del stack">
    <img src="https://skillicons.dev/icons?i=java,spring,hibernate,maven,postgres,mysql,git,github,idea,vscode,postman&perline=11" alt="Stack: Java, Spring, Hibernate, Maven, PostgreSQL, MySQL, Git, GitHub, IntelliJ IDEA, VS Code, Postman" />
  </a>
</p>

<p align="center">
  <em>Stack base · Capa de persistencia · Herramientas de build, control de versiones, IDE y pruebas REST</em>
</p>

---

## Tabla de contenido

1. [Equipo](#equipo)
2. [Stack tecnológico](#stack-tecnologico)
3. [Arquitectura general](#arquitectura-general)
4. [Microservicios y puertos](#microservicios-y-puertos)
5. [Reglas de negocio implementadas](#reglas-de-negocio-implementadas)
6. [Comunicación inter-microservicios (WebClient)](#comunicacion-inter-microservicios-webclient)
7. [Spring Security — Usuarios y endpoints públicos/privados](#spring-security--usuarios-y-endpoints-publicosprivados)
8. [Estructura del proyecto (patrón CSR)](#estructura-del-proyecto-patron-csr)
9. [Maven multi-módulo y `pom.xml` padre](#maven-multi-modulo-y-pomxml-padre)
10. [Requisitos previos](#requisitos-previos)
11. [Cómo compilar y ejecutar](#como-compilar-y-ejecutar)
12. [Datos iniciales de prueba](#datos-iniciales-de-prueba)
13. [Pruebas con Postman](#pruebas-con-postman)
14. [Códigos HTTP y formato de errores](#codigos-http-y-formato-de-errores)
15. [Logs estructurados (SLF4J)](#logs-estructurados-slf4j)
16. [Defensa técnica — preguntas frecuentes](#defensa-tecnica--preguntas-frecuentes)

---

## Equipo

| Integrante | Rol | Aporte principal |
|---|---|---|
| Estudiante 1 | Backend / Arquitectura | Modelado y MS de plantas, generadores, telemetría, alertas |
| Estudiante 2 | Backend / Reglas de negocio | MS de mantención, técnicos, inventario, contratos |
| Estudiante 3 | Backend / Integración | MS de inyección, facturación, reportes y WebClient |

> Reemplazar con los nombres reales y RUT del equipo antes de subir a GitHub.

---

## Stack tecnológico

| Capa | Tecnología | Versión |
|---|---|---|
| Lenguaje | Java | 17 |
| Build | Apache Maven | 3.9+ (multi-módulo) |
| Framework | Spring Boot | 3.3.5 |
| Web | Spring Web (REST) | 6.1.x |
| Comunicación remota | **Spring WebFlux + WebClient** | 6.1.x |
| Seguridad | **Spring Security 6** (HTTP Basic + roles, encoder `{noop}` como en clase) | 6.3.x |
| Validaciones | **Bean Validation (JSR-380)** + Hibernate Validator | — |
| Logs | **SLF4J + Logback** | — |
| Persistencia | **Polyglot**: JPA + Hibernate sobre 4 motores distintos (ver tabla abajo) | — |
| Pruebas REST | Postman | 10+ |

### Persistencia polyglot por microservicio

Cada microservicio elige el motor que más le acomoda — uno de los grandes
beneficios de la arquitectura de microservicios. Esta tabla resume la
distribución:

| MS | Motor | Tipo | Por qué |
|---|---|---|---|
| `ms-plantas` | **PostgreSQL InsForge (cloud)** | Relacional remoto | Igual a clase EA2 Clase-1 (DB Online) |
| `ms-generadores` | **PostgreSQL InsForge (cloud)** | Relacional remoto | Datos relacionados con plantas |
| `ms-telemetria` | **H2 in-memory** | Embebido efímero | Lecturas de alta frecuencia, datos efímeros |
| `ms-alertas` | **H2 in-memory** | Embebido efímero | Notificaciones temporales |
| `ms-mantencion` | **MySQL local** | Relacional local | Motor alternativo común en industria |
| `ms-tecnicos` | **MySQL local** | Relacional local | Datos transaccionales junto con mantención |
| `ms-inventario` | **H2 file-based** | Embebido persistente | Stock + histórico de solicitudes de compra |
| `ms-contratos` | **H2 file-based** | Embebido persistente | Contratos PPA con saldo persistente |
| `ms-inyeccion` | **H2 file-based** | Embebido persistente | Histórico regulatorio CEN |
| `ms-facturacion` | **H2 file-based** | Embebido persistente | Documentos contables persistentes |
| `ms-reportes` | **H2 file-based** | Embebido persistente | Reportes consolidados auditables |

**Datos iniciales:** se cargan vía `CommandLineRunner` en cada
`config/DataLoader.java`. Los `DataLoader` validan `count() == 0` para no
duplicar datos al reiniciar las BD persistentes.

### Diagrama de despliegue — persistencia polyglot

Cada microservicio se conecta a su **propio** motor de BD. Ningún MS
comparte tablas con otro; toda integración pasa por la API REST. El
diagrama UML de despliegue lo deja explícito:

```mermaid
flowchart TB
    subgraph cloud["☁️ PostgreSQL InsForge (cloud)"]
        pgPlantas[(plantasdb)]
        pgGen[(generadoresdb)]
    end

    subgraph mysql["🐬 MySQL 8 local"]
        mysqlMant[(ms_mantencion)]
        mysqlTec[(ms_tecnicos)]
    end

    subgraph h2mem["💨 H2 in-memory (efímero)"]
        h2Tele[(telemetriadb)]
        h2Alert[(alertasdb)]
    end

    subgraph h2file["💾 H2 file-based (./data/*.mv.db)"]
        h2Inv[(inventariodb)]
        h2Cont[(contratosdb)]
        h2Iny[(inyecciondb)]
        h2Fac[(facturaciondb)]
        h2Rep[(reportesdb)]
    end

    msPlantas["ms-plantas :8081"] --> pgPlantas
    msGen["ms-generadores :8082"] --> pgGen
    msTele["ms-telemetria :8083"] --> h2Tele
    msAlert["ms-alertas :8084"] --> h2Alert
    msMant["ms-mantencion :8085"] --> mysqlMant
    msTec["ms-tecnicos :8086"] --> mysqlTec
    msInv["ms-inventario :8087"] --> h2Inv
    msCont["ms-contratos :8088"] --> h2Cont
    msIny["ms-inyeccion :8089"] --> h2Iny
    msFac["ms-facturacion :8090"] --> h2Fac
    msRep["ms-reportes :8091"] --> h2Rep

    classDef ms fill:#e3f2fd,stroke:#1976d2,stroke-width:2px,color:#0d47a1
    class msPlantas,msGen,msTele,msAlert,msMant,msTec,msInv,msCont,msIny,msFac,msRep ms
```

> **Cómo defenderlo:** «cada microservicio es dueño de sus datos y elige
> el motor que más le acomoda. PostgreSQL cloud para los datos de catálogo
> que ya teníamos remotos; MySQL local para datos transaccionales pesados;
> H2 in-memory para datos efímeros de alta frecuencia; y H2 file para
> datos que deben sobrevivir el reinicio».

---

## Arquitectura general

El siguiente **diagrama UML de componentes en Mermaid** muestra los 11
microservicios, sus puertos y las llamadas WebClient entre ellos.
GitHub, GitLab, VS Code y la mayoría de visores Markdown lo renderizan
automáticamente.

```mermaid
flowchart LR
    Cliente([Cliente / Postman])

    subgraph plantas_dominio["Dominio: Plantas y Generación"]
        msPlantas["ms-plantas<br/>:8081"]
        msGeneradores["ms-generadores<br/>:8082"]
    end

    subgraph monitoreo["Dominio: Monitoreo en tiempo real"]
        msTelemetria["ms-telemetria<br/>:8083"]
        msAlertas["ms-alertas<br/>:8084"]
    end

    subgraph mantencion_dominio["Dominio: Mantención"]
        msMantencion["ms-mantencion<br/>:8085"]
        msTecnicos["ms-tecnicos<br/>:8086"]
        msInventario["ms-inventario<br/>:8087"]
    end

    subgraph comercial["Dominio: Comercial y Regulatorio"]
        msContratos["ms-contratos<br/>:8088"]
        msInyeccion["ms-inyeccion<br/>:8089"]
        msFacturacion["ms-facturacion<br/>:8090"]
        msReportes["ms-reportes<br/>:8091"]
    end

    Cliente -->|REST| msPlantas
    Cliente -->|REST| msGeneradores
    Cliente -->|REST| msTelemetria
    Cliente -->|REST| msMantencion
    Cliente -->|REST| msFacturacion
    Cliente -->|REST| msReportes

    msGeneradores -->|WebClient<br/>GET planta| msPlantas
    msTelemetria -->|WebClient<br/>GET/PATCH generador R1| msGeneradores
    msTelemetria -->|WebClient<br/>POST alerta R1| msAlertas
    msMantencion -->|WebClient<br/>elegibilidad R5| msTecnicos
    msMantencion -->|WebClient<br/>reservar stock R3| msInventario
    msMantencion -->|WebClient<br/>estado FUERA_DE_SERVICIO R2| msGeneradores
    msInyeccion -->|WebClient<br/>valida telemetría| msTelemetria
    msFacturacion -->|WebClient<br/>consumo PPA R4| msContratos
    msReportes -->|WebClient| msTelemetria
    msReportes -->|WebClient| msInyeccion
    msReportes -->|WebClient| msContratos

    classDef ms fill:#e3f2fd,stroke:#1976d2,stroke-width:2px,color:#0d47a1
    classDef cli fill:#fff3e0,stroke:#f57c00,stroke-width:2px,color:#e65100
    class msPlantas,msGeneradores,msTelemetria,msAlertas,msMantencion,msTecnicos,msInventario,msContratos,msInyeccion,msFacturacion,msReportes ms
    class Cliente cli
```

> **Tip:** si abres este `README.md` en GitHub o en VS Code con la
> extensión *Markdown Preview Mermaid Support*, el diagrama se renderiza
> visualmente. En editores que no soporten Mermaid, se ve como código.

Cada microservicio:
- Es **autónomo** (puerto, datos, security, exception handler propios).
- Se comunica vía **WebClient** (no Feign).
- Aplica **patrón CSR**: `Controller → Service → Repository`.
- Devuelve siempre **JSON estructurado** mediante `ResponseEntity`.

---

## Microservicios y puertos

| # | Microservicio | Puerto | Path base | Responsabilidad |
|---|---|---|---|---|
| 1 | `ms-plantas` | 8081 | `/api/v1/plantas` | CRUD plantas/parques (eólica, fotovoltaica, hidráulica) |
| 2 | `ms-generadores` | 8082 | `/api/v1/generadores` | CRUD generadores, consume `ms-plantas` para `/detalle` |
| 3 | `ms-telemetria` | 8083 | `/api/v1/telemetria` | Lecturas cada 15 min, **R1**, consume `ms-generadores`/`ms-alertas` |
| 4 | `ms-alertas` | 8084 | `/api/v1/alertas` | Alarmas y anomalías (apertura/cierre) |
| 5 | `ms-mantencion` | 8085 | `/api/v1/mantenciones` | Órdenes preventivas/correctivas, **R2-R3-R5** |
| 6 | `ms-tecnicos` | 8086 | `/api/v1/tecnicos` | Técnicos y certificaciones, expone validador **R5** |
| 7 | `ms-inventario` | 8087 | `/api/v1/inventario` | Componentes, stock y solicitudes, expone validador **R3** |
| 8 | `ms-contratos` | 8088 | `/api/v1/contratos` | Contratos PPA, expone saldo y registra consumo (**R4**) |
| 9 | `ms-inyeccion` | 8089 | `/api/v1/inyecciones` | Reportes al CEN, valida telemetría vía WebClient |
| 10 | `ms-facturacion` | 8090 | `/api/v1/facturas` | Facturación, aplica **R4** vía `ms-contratos` |
| 11 | `ms-reportes` | 8091 | `/api/v1/reportes` | **Consume 3 MS** (telemetría, inyección, contratos) |

---

## Reglas de negocio implementadas

Las **5 reglas obligatorias** del caso están codificadas en la capa
`Service` de los MS correspondientes y son verificables en tiempo real
con Postman.

### R1 — Telemetría obligatoria cada 15 minutos
- **MS responsable:** `ms-telemetria` (`TelemetriaService.verificarContinuidad`)
- **Acción:** detecta bloques de 15 min sin lectura, dispara alerta
  `DATOS_FALTANTES` (vía WebClient a `ms-alertas`) y marca el generador
  como `INCOMUNICACION` (vía WebClient a `ms-generadores`).
- **Endpoint:** `GET /api/v1/telemetria/generador/{id}/continuidad?desde=...&hasta=...`

### R2 — Mantención bloquea generación
- **MS responsable:** `ms-mantencion` (`MantencionService.crear/iniciar/cerrar`)
- **Acción:** al activar/iniciar una orden, marca el generador como
  `FUERA_DE_SERVICIO` (vía WebClient a `ms-generadores`). Al cerrar, lo
  vuelve a `OPERATIVO`.
- **Endpoints:** `POST /api/v1/mantenciones`, `PATCH /{id}/iniciar`, `PATCH /{id}/cerrar`

### R3 — Repuesto obligatorio antes de mantención correctiva
- **MS responsable:** `ms-mantencion` consultando a `ms-inventario`.
- **Acción:** si `tipoMantencion=CORRECTIVA`, reserva stock vía WebClient
  (`POST /api/v1/inventario/reservar`). Si stock=0, la orden queda en
  `BLOQUEADA_POR_STOCK` y se genera `SolicitudCompra` automática.

### R4 — Contrato PPA no superable
- **MS responsable:** `ms-facturacion` consultando a `ms-contratos`.
- **Acción:** al emitir factura, llama a
  `PATCH /api/v1/contratos/{id}/consumo`. Si el total acumulado del
  período excede `energiaComprometidaMwhMensual`, `ms-contratos` lanza
  `BusinessException` (HTTP 422) con el saldo disponible.

### R5 — Técnico certificado por tipo de planta
- **MS responsable:** `ms-mantencion` consultando a `ms-tecnicos`.
- **Acción:** antes de crear la orden, llama a
  `GET /api/v1/tecnicos/{id}/elegibilidad/{tipoPlanta}`. Se valida que el
  técnico (a) tenga la certificación, (b) esté vigente y (c) esté disponible.

### Diagrama de secuencia — Crear orden de mantención correctiva

Este es el endpoint que **dispara las tres reglas R5 → R3 → R2 en cadena**.
Es la mejor evidencia del valor de la arquitectura distribuida: una sola
llamada del cliente desencadena 3 WebClient a 3 MS distintos.

```mermaid
sequenceDiagram
    actor Cliente
    participant MC as ms-mantencion<br/>:8085
    participant MT as ms-tecnicos<br/>:8086
    participant MI as ms-inventario<br/>:8087
    participant MG as ms-generadores<br/>:8082

    Cliente->>+MC: POST /api/v1/mantenciones<br/>{tipoMantencion: CORRECTIVA,<br/>tecnicoId, componenteRequerido}

    Note over MC,MT: R5 — validar elegibilidad del técnico
    MC->>+MT: WebClient GET /tecnicos/{id}/elegibilidad/{tipoPlanta}
    alt técnico no certificado / no vigente
        MT-->>MC: {elegible: false, motivo}
        MC-->>Cliente: 422 R5 violada
    else técnico OK
        MT-->>-MC: {elegible: true}
    end

    Note over MC,MI: R3 — reservar stock (sólo CORRECTIVA)
    MC->>+MI: WebClient POST /inventario/reservar
    alt stock = 0
        MI-->>MC: {disponible: false, solicitudCompraId}
        Note over MC: estado = BLOQUEADA_POR_STOCK
    else stock OK
        MI-->>-MC: {disponible: true}
    end

    Note over MC,MG: R2 — bloquear generador
    MC->>+MG: WebClient PATCH /generadores/{id}/estado<br/>?estado=FUERA_DE_SERVICIO
    MG-->>-MC: 200 OK

    MC-->>-Cliente: 201 Created {orden creada}
```

> **Cómo defenderlo:** «en un monolito esto sería un único método con
> 3 queries a la misma BD. En microservicios cada validación es
> propiedad del MS dueño del dato, y `ms-mantencion` orquesta. Si mañana
> el equipo de inventario cambia su lógica de stock, no toco mantención».

### Diagrama de estados — Ciclo de vida del Generador

R1 y R2 se manifiestan como **transiciones de estado** sobre la entidad
`Generador` (campo `estado` en `ms-generadores`). Este diagrama resume
todas las transiciones válidas:

```mermaid
stateDiagram-v2
    [*] --> OPERATIVO: Alta del<br/>generador

    OPERATIVO --> INCOMUNICACION: R1<br/>15 min sin<br/>telemetría
    INCOMUNICACION --> OPERATIVO: Lectura<br/>recuperada

    OPERATIVO --> FUERA_DE_SERVICIO: R2<br/>POST/PATCH<br/>mantención iniciada
    FUERA_DE_SERVICIO --> OPERATIVO: R2<br/>PATCH mantención<br/>cerrada

    OPERATIVO --> EN_MANTENCION: PATCH manual<br/>(operador)
    EN_MANTENCION --> OPERATIVO: PATCH manual<br/>(operador)

    FUERA_DE_SERVICIO --> [*]: Baja del<br/>generador
    OPERATIVO --> [*]: Baja del<br/>generador
```

> **Cómo defenderlo:** «el estado del generador no es un detalle de
> presentación, es una propiedad de negocio. R1 y R2 son transiciones
> automáticas disparadas por otros MS vía WebClient; el operador sólo
> puede mover entre `OPERATIVO ↔ EN_MANTENCION` manualmente».

---

## Comunicación inter-microservicios (WebClient)

| MS Origen | MS Destino | Endpoint consumido | Propósito |
|---|---|---|---|
| `ms-generadores` | `ms-plantas` | `GET /api/v1/plantas/{id}` | Enriquecer detalle del generador |
| `ms-telemetria` | `ms-generadores` | `GET /api/v1/generadores/{id}` y `PATCH .../estado` | Validar generador y marcar `INCOMUNICACION` (R1) |
| `ms-telemetria` | `ms-alertas` | `POST /api/v1/alertas` | Emitir alerta `DATOS_FALTANTES` (R1) |
| `ms-mantencion` | `ms-tecnicos` | `GET /api/v1/tecnicos/{id}/elegibilidad/{tipo}` | Validar R5 |
| `ms-mantencion` | `ms-inventario` | `POST /api/v1/inventario/reservar` | Validar R3 |
| `ms-mantencion` | `ms-generadores` | `PATCH /api/v1/generadores/{id}/estado` | Aplicar R2 |
| `ms-inyeccion` | `ms-telemetria` | `GET /api/v1/telemetria/generador/{id}` | Validar telemetría antes de reporte CEN |
| `ms-facturacion` | `ms-contratos` | `GET /{id}` y `PATCH /{id}/consumo` | Validar R4 |
| `ms-reportes` | `ms-telemetria`, `ms-inyeccion`, `ms-contratos` | `GET` listas | **Consolidación regulatoria (≥3 MS)** |

**Manejo de errores en WebClient:**
- Timeout de conexión: 5 segundos.
- Timeout de respuesta: 5 segundos.
- Errores 4xx/5xx remotos se transforman en `BusinessException` local cuando son críticos.
- Si el MS remoto no responde, se registra log `error` y se maneja
  graciosamente (ej. `ms-reportes` continúa con datos parciales).

### Diagrama de secuencia — Reporte CEN consolidado (`ms-reportes`)

El POST a `/api/v1/reportes` es el **endpoint estrella** del proyecto:
una sola llamada del cliente provoca tres llamadas WebClient en cadena
y persiste un reporte auditable. Es el ejemplo más claro del **patrón
orquestador/aggregator**.

```mermaid
sequenceDiagram
    actor Cliente
    participant MR as ms-reportes<br/>:8091
    participant MT as ms-telemetria<br/>:8083
    participant MI as ms-inyeccion<br/>:8089
    participant MC as ms-contratos<br/>:8088
    participant H2 as H2 file<br/>reportesdb

    Cliente->>+MR: POST /api/v1/reportes<br/>{tipo: CEN, periodo, plantaId}

    MR->>+MT: WebClient GET /api/v1/telemetria
    alt ms-telemetria caído
        MT--xMR: ❌
        Note over MR: graceful degradation:<br/>lecturas = []
    else OK
        MT-->>-MR: [lecturas]
    end

    MR->>+MI: WebClient GET /inyecciones?planta&periodo
    MI-->>-MR: [inyecciones]

    MR->>+MC: WebClient GET /api/v1/contratos
    MC-->>-MR: [contratos]

    Note over MR: Agrega KPIs:<br/>totalLecturasTelemetria,<br/>mwhInyectadosPeriodo,<br/>totalContratosVigentes
    MR->>+H2: save(Reporte)<br/>Map → JSON CLOB
    H2-->>-MR: id generado

    MR-->>-Cliente: 201 Created<br/>{reporte consolidado}
```

> **Cómo defenderlo:** «`ms-reportes` no tiene datos propios; su valor
> está en consolidar los datos de otros 3 MS. Si alguno cae, el reporte
> se genera con datos parciales (graceful degradation) — un MS de
> auditoría jamás debería fallar porque uno de sus orígenes falla».

---

## Spring Security — Usuarios y endpoints públicos/privados

Cada microservicio expone su propio `SecurityFilterChain` con autenticación
**HTTP Basic**, y dos usuarios en memoria con contraseñas en texto plano
(prefijo `{noop}` — patrón visto en clase de Spring Security):

| Usuario | Contraseña | Roles |
|---|---|---|
| `admin` | `1234` | `ROLE_ADMIN`, `ROLE_USER` |
| `user`  | `1234` | `ROLE_USER` |

### Endpoints **públicos** (no requieren auth)

| MS | Endpoint público |
|---|---|
| Todos | `GET /actuator/health`, `GET /actuator/info` |
| `ms-plantas` | `GET /api/v1/plantas`, `GET /api/v1/plantas/**` |
| `ms-generadores` | `GET /api/v1/generadores`, `GET /api/v1/generadores/**` |
| `ms-telemetria` | `GET /api/v1/telemetria`, `GET /api/v1/telemetria/**` |
| `ms-alertas` | `GET /api/v1/alertas`, `GET /api/v1/alertas/**` |
| `ms-tecnicos` | `GET /api/v1/tecnicos/{id}/certificacion-vigente`, `GET /api/v1/tecnicos/{id}/elegibilidad/**` |
| `ms-inventario` | `GET /api/v1/inventario`, `GET /api/v1/inventario/**` |
| `ms-contratos` | `GET /api/v1/contratos`, `GET /api/v1/contratos/**` |
| `ms-inyeccion` | `GET /api/v1/inyecciones`, `GET /api/v1/inyecciones/**` |
| `ms-mantencion` | `GET /api/v1/mantenciones`, `GET /api/v1/mantenciones/**` |

### Endpoints **privados** (requieren autenticación)

| MS | Operación | Acceso |
|---|---|---|
| `ms-plantas` | POST/PUT/DELETE | `ROLE_ADMIN` |
| `ms-generadores` | POST/PUT/DELETE/PATCH | `ROLE_ADMIN` |
| `ms-telemetria` | POST/DELETE | autenticado |
| `ms-alertas` | POST/PUT/DELETE/PATCH | autenticado |
| `ms-tecnicos` | listar, GET por id | autenticado |
| `ms-tecnicos` | POST/PUT/DELETE | `ROLE_ADMIN` |
| `ms-inventario` | POST/PUT/DELETE/PATCH | autenticado |
| `ms-contratos` | POST/PUT/DELETE/PATCH | `ROLE_ADMIN` |
| `ms-mantencion` | POST/PUT/DELETE/PATCH | autenticado |
| `ms-inyeccion` | POST/PUT/DELETE/PATCH | autenticado |
| `ms-facturacion` | listar, GET | autenticado |
| `ms-facturacion` | POST/DELETE/PATCH | `ROLE_ADMIN` |
| `ms-reportes` | listar, GET | autenticado |
| `ms-reportes` | POST/DELETE | `ROLE_ADMIN` |

**Todo endpoint privado debe enviar header HTTP Basic:**
```
Authorization: Basic YWRtaW46MTIzNA==    (admin:1234 en Base64)
```
En Postman se configura en pestaña **Authorization → Basic Auth** con
usuario `admin` y contraseña `1234`.

---

## Estructura del proyecto (patrón CSR)

Multi-módulo Maven; un módulo por microservicio. Cada uno respeta el
patrón **Controller-Service-Repository**:

```
viento-sur-energia/
├── pom.xml                         (parent: dependencias compartidas)
├── README.md
├── ms-plantas/
│   ├── pom.xml
│   └── src/main/java/cl/duoc/vientosur/plantas/
│       ├── MsPlantasApplication.java
│       ├── controller/PlantaController.java     ← REST
│       ├── service/PlantaService.java           ← Lógica de negocio
│       ├── repository/PlantaRepository.java     ← Datos en memoria
│       ├── model/Planta.java                    ← Dominio (POJO)
│       ├── dto/PlantaDto.java                   ← Bean Validation
│       ├── config/SecurityConfig.java
│       └── exception/
│           ├── ApiError.java
│           ├── BusinessException.java
│           ├── ResourceNotFoundException.java
│           └── GlobalExceptionHandler.java      (@ControllerAdvice)
├── ms-generadores/  ...   (misma estructura + client/PlantasClient.java)
├── ms-telemetria/   ...   (misma estructura + client/* + WebClientConfig)
├── ms-alertas/      ...
├── ms-tecnicos/     ...
├── ms-inventario/   ...
├── ms-contratos/    ...
├── ms-mantencion/   ...   (3 clients: tecnicos, inventario, generadores)
├── ms-inyeccion/    ...
├── ms-facturacion/  ...
└── ms-reportes/     ...   (3 clients: telemetria, inyeccion, contratos)
```

### Diagrama de clases — Patrón CSR (Controller-Service-Repository)

El siguiente **diagrama UML de clases** ilustra el patrón CSR usando
`ms-plantas` como ejemplo. La estructura se repite idéntica en los 11
microservicios:

```mermaid
classDiagram
    class PlantaController {
        -PlantaService service
        +listar() ResponseEntity~List~Planta~~
        +obtener(Long id) ResponseEntity~Planta~
        +crear(PlantaDto) ResponseEntity~Planta~
        +actualizar(Long id, PlantaDto) ResponseEntity~Planta~
        +eliminar(Long id) ResponseEntity~Void~
    }

    class PlantaService {
        -PlantaRepository repository
        +listar() List~Planta~
        +obtener(Long id) Planta
        +crear(PlantaDto) Planta
        +actualizar(Long id, PlantaDto) Planta
        +eliminar(Long id) void
    }

    class PlantaRepository {
        <<interface>>
        +findAll() List~Planta~
        +findById(Long) Optional~Planta~
        +save(Planta) Planta
        +deleteById(Long) void
    }

    class Planta {
        <<Entity>>
        -Long id
        -String nombre
        -String tipoFuente
        -String region
        -Double capacidadInstaladaMw
    }

    class PlantaDto {
        <<DTO + Bean Validation>>
        -String nombre @NotBlank
        -String tipoFuente @Pattern
        -Double capacidadInstaladaMw @Positive
    }

    class GlobalExceptionHandler {
        <<@ControllerAdvice>>
        +handleNotFound(...) ApiError
        +handleBusiness(...) ApiError
        +handleValidation(...) ApiError
    }

    PlantaController --> PlantaService : usa
    PlantaService --> PlantaRepository : usa
    PlantaRepository ..> Planta : maneja
    PlantaController ..> PlantaDto : recibe @Valid
    PlantaController ..> GlobalExceptionHandler : delega errores
```

> **Cómo defenderlo:** «el Controller no sabe de BD ni de reglas; el
> Service no sabe de HTTP; el Repository no sabe de validaciones. Cada
> capa tiene una sola responsabilidad. El DTO existe para validar la
> entrada antes de que toque al Service; la Entity es lo que se persiste».

---

## Maven multi-módulo y `pom.xml` padre

El proyecto está organizado como un **Maven multi-módulo**: hay un único
`pom.xml` en la raíz (el _parent_ o "padre") y cada microservicio tiene
su propio `pom.xml` (los _hijos_). Cada hijo **hereda** del padre la
configuración común y solo declara lo específico suyo.

> Esto es estándar de la industria para sistemas con varios servicios. Un
> solo `mvn clean install` desde la raíz compila los 11 MS en orden, y
> evita repetir 11 veces las mismas dependencias.

### Lo que vive en el `pom.xml` padre (raíz)

```xml
<project>
    <modelVersion>4.0.0</modelVersion>

    <groupId>cl.duoc.vientosur</groupId>
    <artifactId>viento-sur-parent</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>            <!-- (1) -->

    <parent>                              <!-- (2) -->
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
    </parent>

    <properties>
        <java.version>17</java.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
    </properties>

    <modules>                             <!-- (3) -->
        <module>ms-plantas</module>
        <module>ms-generadores</module>
        ... (los 11 MS) ...
    </modules>

    <dependencies>                        <!-- (4) -->
        <!-- Heredadas por TODOS los MS -->
        <dependency>spring-boot-starter-web</dependency>
        <dependency>spring-boot-starter-validation</dependency>
        <dependency>spring-boot-starter-security</dependency>
        <dependency>spring-boot-starter-webflux</dependency>
        <dependency>spring-boot-starter-actuator</dependency>
        <dependency>spring-boot-starter-test</dependency>
    </dependencies>
</project>
```

**Qué hace cada parte:**

1. **`<packaging>pom</packaging>`** — declara que este `pom.xml` NO genera
   un `.jar`, solo agrupa módulos.
2. **`<parent>`** — heredamos de `spring-boot-starter-parent` para que
   Maven gestione automáticamente las versiones de las librerías Spring
   y nosotros no tengamos que escribir `<version>` en cada dependencia.
3. **`<modules>`** — lista de carpetas de microservicios. Maven los
   compila en orden y resuelve las dependencias entre ellos si las hay.
4. **`<dependencies>`** — librerías compartidas por **todos** los MS.
   Spring Web (REST), Validation (Bean Validation), Security, WebFlux
   (WebClient), Actuator (healthcheck) y Test van aquí. **No** repetimos
   estas dependencias en los 11 hijos.

### Lo que vive en el `pom.xml` de cada hijo (microservicio)

Cada MS tiene un `pom.xml` mínimo: solo declara su nombre y las
dependencias **específicas** suyas (típicamente JPA + driver de su BD).

```xml
<project>
    <parent>                                <!-- (1) -->
        <groupId>cl.duoc.vientosur</groupId>
        <artifactId>viento-sur-parent</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>ms-plantas</artifactId>     <!-- (2) -->
    <description>Microservicio de Plantas (BD: PostgreSQL InsForge)</description>

    <dependencies>                          <!-- (3) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

1. **`<parent>`** apunta al padre — así hereda Java 17, Spring Boot 3.3.5,
   y las 6 dependencias compartidas.
2. **`<artifactId>`** es el nombre único del MS.
3. **`<dependencies>`** trae solo lo específico de este MS (JPA + driver).

### Beneficios prácticos

| Sin parent (11 pom.xml independientes) | Con parent (este proyecto) |
|---|---|
| Repetir Spring Boot version 11 veces | Se declara 1 vez en el padre |
| Repetir 6 dependencias en cada hijo | Se heredan automáticamente |
| 11 builds separados (`cd ms-X; mvn install` × 11) | Un solo `mvn clean install` desde la raíz |
| Actualizar Spring Boot = editar 11 archivos | Editar solo el padre |
| Sin orden de compilación garantizado | Maven respeta el orden de `<modules>` |

### Cómo replicar este patrón en tu propio proyecto

Para que los alumnos puedan armar su propia EV2 con el mismo patrón:

1. **Crear la carpeta raíz** (ej: `mi-proyecto/`).
2. **Crear el `pom.xml` padre** en la raíz copiando el de este proyecto y
   ajustando `groupId`, `artifactId` y la lista de `<modules>`.
3. **Por cada microservicio:**
   - Crear una carpeta hija (ej: `mi-proyecto/ms-clientes/`).
   - Adentro, un `pom.xml` con `<parent>` apuntando al padre.
   - Su `<artifactId>` debe coincidir con el nombre puesto en `<modules>`.
   - Estructura estándar de Spring Boot: `src/main/java/...`,
     `src/main/resources/application.properties`.
4. **Compilar todo desde la raíz:**
   ```bash
   mvn clean install -DskipTests
   ```
   Maven detecta el padre, recorre los módulos en orden, y genera un
   `.jar` por cada hijo en su `target/`.

> **Tip de IntelliJ/VS Code:** abrir la carpeta raíz como proyecto. El
> IDE detecta automáticamente la jerarquía multi-módulo y permite correr
> cada MS individualmente desde su clase `*Application.java`.

---

## Requisitos previos

| Herramienta | Versión mínima | Cómo verificar |
|---|---|---|
| JDK | 17+ | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Postman | 10+ | descarga: https://www.postman.com/downloads/ |
| Puerto libres | 8081-8091 | `netstat -ano | findstr "8081"` |
| IDE | IntelliJ IDEA / VS Code | recomendado |
| MySQL 8+ | (opcional) para `ms-mantencion` y `ms-tecnicos` | `mysql --version` |
| Conexión a internet | (opcional) para `ms-plantas` y `ms-generadores` (PostgreSQL InsForge cloud) | — |

> Los MS con **H2 in-memory** y **H2 file-based** no requieren instalación
> adicional. Si no se tiene MySQL ni internet, esos 7 MS funcionan
> igualmente y los otros 4 simplemente fallarán al conectarse a su BD.

### Setup de MySQL local (`ms-mantencion`, `ms-tecnicos`)

Una vez instalado MySQL 8+, crear las dos bases y el usuario:

```sql
CREATE DATABASE ms_mantencion CHARACTER SET utf8mb4;
CREATE DATABASE ms_tecnicos   CHARACTER SET utf8mb4;
CREATE USER 'vientosur'@'localhost' IDENTIFIED BY 'vientosur';
GRANT ALL ON ms_mantencion.* TO 'vientosur'@'localhost';
GRANT ALL ON ms_tecnicos.*   TO 'vientosur'@'localhost';
FLUSH PRIVILEGES;
```

Hibernate (con `ddl-auto=update`) creará las tablas automáticamente al
arrancar el MS por primera vez.

### PostgreSQL InsForge (`ms-plantas`, `ms-generadores`)

Estos dos MS usan las credenciales del PostgreSQL cloud que vimos en clase
EA2 Clase-1. Vienen pre-configuradas en el `application.properties`. Si la
conexión no responde, cambiar a H2 in-memory editando esas 4 líneas del
`application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:plantasdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
```

Y agregar la dependencia H2 en el `pom.xml` del MS afectado.

### Consolas web de H2

Los 7 MS con H2 exponen una consola web para ver el estado de la BD:

| MS | URL de la consola H2 | JDBC URL para conectar |
|---|---|---|
| `ms-telemetria` | http://localhost:8083/h2-console | `jdbc:h2:mem:telemetriadb` |
| `ms-alertas` | http://localhost:8084/h2-console | `jdbc:h2:mem:alertasdb` |
| `ms-inventario` | http://localhost:8087/h2-console | `jdbc:h2:file:./data/inventariodb` |
| `ms-contratos` | http://localhost:8088/h2-console | `jdbc:h2:file:./data/contratosdb` |
| `ms-inyeccion` | http://localhost:8089/h2-console | `jdbc:h2:file:./data/inyecciondb` |
| `ms-facturacion` | http://localhost:8090/h2-console | `jdbc:h2:file:./data/facturaciondb` |
| `ms-reportes` | http://localhost:8091/h2-console | `jdbc:h2:file:./data/reportesdb` |

Usuario: `sa`, contraseña: (vacía).

---

## Cómo compilar y ejecutar

### Compilar todo el proyecto

Desde la raíz `viento-sur-energia/`:

```bash
mvn clean install -DskipTests
```

Esto descarga dependencias y compila los **11 módulos** generando los
`*-1.0.0.jar` en cada `target/`.

### Ejecutar un microservicio individual

**Opción A — desde Maven:**
```bash
cd ms-plantas
mvn spring-boot:run
```

**Opción B — desde el JAR:**
```bash
java -jar ms-plantas/target/ms-plantas-1.0.0.jar
```

**Opción C — desde IntelliJ:**
abrir el proyecto raíz, hacer clic en el icono ▶ junto a la clase
`MsPlantasApplication.java`.

### Orden recomendado de arranque

Para que las dependencias de WebClient resuelvan correctamente, levantar
los MS en este orden (en terminales separadas):

1. `ms-plantas` (8081)
2. `ms-generadores` (8082)
3. `ms-alertas` (8084)
4. `ms-telemetria` (8083)
5. `ms-tecnicos` (8086)
6. `ms-inventario` (8087)
7. `ms-contratos` (8088)
8. `ms-mantencion` (8085)
9. `ms-inyeccion` (8089)
10. `ms-facturacion` (8090)
11. `ms-reportes` (8091)

> Si un MS dependiente arranca antes que su dependencia, la primera
> llamada WebClient mostrará un log de error pero el MS no fallará.

### Verificar que cada MS está vivo

```bash
curl http://localhost:8081/actuator/health
# {"status":"UP"}
```

---

## Datos iniciales de prueba

Cada MS carga datos de ejemplo al arrancar mediante un bean
`config/DataLoader.java` que implementa `CommandLineRunner` (Spring Boot
lo ejecuta tras el bootstrap). Los DataLoaders chequean `repository.count()`
para no duplicar al reiniciar BDs persistentes.

| MS | Datos iniciales |
|---|---|
| `ms-plantas` | 3 plantas (Punta Corona EOL, Cochrane PV, Petrohué HID) |
| `ms-generadores` | 5 generadores (3 aerogeneradores, 1 panel, 1 hidro) |
| `ms-telemetria` | 3 lecturas iniciales |
| `ms-alertas` | 1 alerta abierta |
| `ms-tecnicos` | 4 técnicos (3 vigentes + 1 con certificación vencida) |
| `ms-inventario` | 4 componentes (uno con stock=0 para probar R3) |
| `ms-contratos` | 3 contratos PPA activos |
| `ms-inyeccion` | 3 inyecciones |
| `ms-mantencion`, `ms-facturacion`, `ms-reportes` | Sin datos iniciales: se generan vía POST porque cada operación dispara reglas de negocio o consolidación entre MS |

---

## Pruebas con Postman

> **Importante:** todos los endpoints `POST/PUT/DELETE/PATCH` requieren
> autenticación. En Postman, pestaña **Authorization → Basic Auth**:
> `username = admin`, `password = 1234`.

### 1. ms-plantas (8081)

#### 1.1 Listar plantas (público)
```
GET http://localhost:8081/api/v1/plantas
```
Esperado: `200 OK` con array de 3 plantas.

#### 1.2 Obtener planta por id (público)
```
GET http://localhost:8081/api/v1/plantas/1
```

#### 1.3 Crear planta (privado, ADMIN)
```
POST http://localhost:8081/api/v1/plantas
Authorization: Basic Auth (admin/1234)
Content-Type: application/json

{
  "nombre": "Parque Eolico Chiloe Norte",
  "tipoFuente": "EOLICA",
  "region": "Los Lagos",
  "comuna": "Quemchi",
  "latitud": -42.1469,
  "longitud": -73.4753,
  "capacidadInstaladaMw": 12.5,
  "estado": "OPERATIVA"
}
```
Esperado: `201 Created` con la planta creada.

#### 1.4 Validación: nombre vacío
```
POST http://localhost:8081/api/v1/plantas
{ "nombre": "", "tipoFuente": "EOLICA", "region": "...", ... }
```
Esperado: `400 Bad Request` con `detalles: ["nombre: El nombre de la planta es obligatorio"]`.

#### 1.5 Validación: tipoFuente inválido
```
POST http://localhost:8081/api/v1/plantas
{ "tipoFuente": "NUCLEAR", ... }
```
Esperado: `400 Bad Request`.

#### 1.6 Actualizar planta (privado)
```
PUT http://localhost:8081/api/v1/plantas/1
{ "nombre": "Parque Punta Corona Ampliado", "tipoFuente": "EOLICA",
  "region": "Los Lagos", "comuna": "Ancud", "latitud": -41.87,
  "longitud": -73.82, "capacidadInstaladaMw": 50.0 }
```

#### 1.7 Eliminar planta (privado)
```
DELETE http://localhost:8081/api/v1/plantas/4
```
Esperado: `204 No Content`.

---

### 2. ms-generadores (8082)

#### 2.1 Listar (público)
```
GET http://localhost:8082/api/v1/generadores
```

#### 2.2 Detalle enriquecido vía WebClient (público)
```
GET http://localhost:8082/api/v1/generadores/1/detalle
```
Devuelve `{ "generador": {...}, "planta": {...} }` (la planta vino de
`ms-plantas` por WebClient).

#### 2.3 Crear generador (privado, valida planta vía WebClient)
```
POST http://localhost:8082/api/v1/generadores
{
  "codigo": "AEG-099",
  "plantaId": 1,
  "tipo": "AEROGENERADOR",
  "modelo": "Vestas V100-2.5",
  "capacidadMw": 2.5,
  "estado": "OPERATIVO",
  "fechaInstalacion": "2026-01-15"
}
```

#### 2.4 Cambiar estado (privado)
```
PATCH http://localhost:8082/api/v1/generadores/1/estado?estado=EN_MANTENCION
```

---

### 3. ms-telemetria (8083) — **Regla R1**

#### 3.1 Listar lecturas (público)
```
GET http://localhost:8083/api/v1/telemetria
```

#### 3.2 Registrar lectura (privado, valida generador vía WebClient)
```
POST http://localhost:8083/api/v1/telemetria
{
  "generadorId": 1,
  "timestamp": "2026-05-04T10:00:00",
  "potenciaMw": 1.85,
  "voltaje": 690.0,
  "corriente": 2680.0,
  "frecuenciaHz": 50.0,
  "estadoSensor": "OK"
}
```

#### 3.3 **Verificar continuidad (R1) — el endpoint clave**
```
GET http://localhost:8083/api/v1/telemetria/generador/1/continuidad?desde=2026-05-04T08:00:00&hasta=2026-05-04T10:00:00
```
Esperado: respuesta con `bloquesFaltantes` y, si hay bloques sin lectura,
`alertaGenerada: true` (se llamó vía WebClient a `ms-alertas` y se marcó
el generador como `INCOMUNICACION` vía `ms-generadores`).

#### 3.4 Validación: frecuencia fuera de rango
```
POST http://localhost:8083/api/v1/telemetria
{ ..., "frecuenciaHz": 80.0, ... }
```
Esperado: `400 Bad Request — frecuenciaHz: must be less than or equal to 65.0`.

---

### 4. ms-alertas (8084)

#### 4.1 Listar alertas (público)
```
GET http://localhost:8084/api/v1/alertas
```

#### 4.2 Crear alerta (privado)
```
POST http://localhost:8084/api/v1/alertas
{
  "generadorId": 1,
  "tipo": "VOLTAJE_BAJO",
  "descripcion": "Voltaje 600V por debajo del umbral 650V",
  "severidad": "MEDIA"
}
```

#### 4.3 Cerrar alerta (privado)
```
PATCH http://localhost:8084/api/v1/alertas/1/cerrar
```

---

### 5. ms-tecnicos (8086) — **Regla R5**

#### 5.1 Listar técnicos (privado, autenticado)
```
GET http://localhost:8086/api/v1/tecnicos
Authorization: Basic Auth
```

#### 5.2 **Verificar certificación vigente (público — R5)**
```
GET http://localhost:8086/api/v1/tecnicos/4/certificacion-vigente
```
Para el técnico id=4 (Verónica Aros con certificación vencida)
devuelve `{ ..., "vigente": false }`.

#### 5.3 **Verificar elegibilidad para tipo de planta (público — R5)**
```
GET http://localhost:8086/api/v1/tecnicos/1/elegibilidad/EOLICA
```
Esperado: `{ ..., "elegible": true }` para Carlos Mansilla.

```
GET http://localhost:8086/api/v1/tecnicos/3/elegibilidad/EOLICA
```
Esperado: `{ ..., "elegible": false, "motivo": "Sin certificacion para EOLICA" }`.

#### 5.4 Crear técnico (privado, ADMIN)
```
POST http://localhost:8086/api/v1/tecnicos
Authorization: Basic Auth (admin/1234)
{
  "rut": "55555555-5",
  "nombre": "Sandra",
  "apellido": "Pizarro",
  "especialidad": "ELECTRICO",
  "certificacionesTipoPlanta": ["FOTOVOLTAICA", "EOLICA"],
  "fechaExpiracionCertificacion": "2027-01-15",
  "plantaAsignadaId": 2,
  "estado": "DISPONIBLE"
}
```

#### 5.5 Validación: RUT inválido
```
POST http://localhost:8086/api/v1/tecnicos
{ "rut": "INVALIDO", ... }
```
Esperado: `400 — rut: RUT invalido. Formato: 12345678-9`.

---

### 6. ms-inventario (8087) — **Regla R3**

#### 6.1 Listar componentes (público)
```
GET http://localhost:8087/api/v1/inventario
```

#### 6.2 Buscar por código (público)
```
GET http://localhost:8087/api/v1/inventario/codigo/INVERSOR-PV
```
(este componente tiene stock=0)

#### 6.3 **Reservar stock (R3 — privado)**
```
POST http://localhost:8087/api/v1/inventario/reservar?codigoComponente=INVERSOR-PV&cantidad=1
Authorization: Basic Auth
```
Esperado: `{ ..., "disponible": false, "estado": "BLOQUEADO_POR_STOCK", "solicitudCompraId": ... }`.
Verificar la solicitud:
```
GET http://localhost:8087/api/v1/inventario/solicitudes-compra
```

#### 6.4 Reposición de stock (privado)
```
PATCH http://localhost:8087/api/v1/inventario/2/reponer?cantidad=5
```

---

### 7. ms-contratos (8088) — **Regla R4**

#### 7.1 Listar contratos (público)
```
GET http://localhost:8088/api/v1/contratos
```

#### 7.2 **Saldo disponible (R4 — público)**
```
GET http://localhost:8088/api/v1/contratos/1/saldo
```
Esperado: `{ "comprometidoMensual": 1500.0, "consumidoPeriodo": 0.0, "saldoDisponible": 1500.0 }`.

#### 7.3 Registrar consumo bajo el límite (privado)
```
PATCH http://localhost:8088/api/v1/contratos/1/consumo?mwhConsumidos=100
Authorization: Basic Auth (admin)
```
Esperado: `200 OK` con `energiaConsumidaMwhPeriodo: 100.0`.

#### 7.4 **Registrar consumo que excede (R4 violada)**
```
PATCH http://localhost:8088/api/v1/contratos/1/consumo?mwhConsumidos=2000
```
Esperado: `422 Unprocessable Entity` con
`message: "R4 violada: el consumo 2000 supera el saldo disponible 1400 MWh del contrato PPA-1001"`.

---

### 8. ms-mantencion (8085) — **Reglas R2, R3, R5**

#### 8.1 Listar órdenes (público)
```
GET http://localhost:8085/api/v1/mantenciones
```

#### 8.2 **Crear orden preventiva con técnico válido (R5 OK)**
```
POST http://localhost:8085/api/v1/mantenciones
Authorization: Basic Auth (admin/1234)
{
  "generadorId": 1,
  "plantaId": 1,
  "tipoPlanta": "EOLICA",
  "tipoMantencion": "PREVENTIVA",
  "descripcion": "Inspeccion mensual de aspas",
  "tecnicoId": 1,
  "fechaProgramada": "2026-06-01T09:00:00"
}
```
Esperado: `201 Created`. **R2 aplicada:** verificar con
`GET http://localhost:8082/api/v1/generadores/1` que el estado pasó a
`FUERA_DE_SERVICIO`.

#### 8.3 **Crear orden con técnico SIN certificación (R5 violada)**
```
POST http://localhost:8085/api/v1/mantenciones
{
  "generadorId": 1,
  "plantaId": 1,
  "tipoPlanta": "EOLICA",
  "tipoMantencion": "PREVENTIVA",
  "descripcion": "test",
  "tecnicoId": 3,
  "fechaProgramada": "2026-06-01T09:00:00"
}
```
(técnico 3 sólo tiene FOTOVOLTAICA). Esperado: `422 Unprocessable Entity`
con mensaje `R5: el tecnico 3 no esta certificado/vigente para tipo EOLICA (Sin certificacion para EOLICA)`.

#### 8.4 **Crear orden correctiva sin stock (R3 violada — bloqueada)**
```
POST http://localhost:8085/api/v1/mantenciones
{
  "generadorId": 4,
  "plantaId": 2,
  "tipoPlanta": "FOTOVOLTAICA",
  "tipoMantencion": "CORRECTIVA",
  "descripcion": "Reemplazo inversor por falla critica",
  "tecnicoId": 3,
  "codigoComponenteRequerido": "INVERSOR-PV",
  "cantidadComponente": 1,
  "fechaProgramada": "2026-06-01T09:00:00"
}
```
Esperado: orden creada con `estado: "BLOQUEADA_POR_STOCK"` y solicitud
de compra creada en `ms-inventario`.

#### 8.5 Iniciar / cerrar orden (R2)
```
PATCH http://localhost:8085/api/v1/mantenciones/1/iniciar
PATCH http://localhost:8085/api/v1/mantenciones/1/cerrar
```
Verificar con `GET ms-generadores/1` que vuelve a `OPERATIVO`.

---

### 9. ms-inyeccion (8089)

#### 9.1 Listar inyecciones (público)
```
GET http://localhost:8089/api/v1/inyecciones
```

#### 9.2 Registrar inyección (privado, valida telemetría vía WebClient)
```
POST http://localhost:8089/api/v1/inyecciones
{
  "generadorId": 1,
  "plantaId": 1,
  "fecha": "2026-05-04",
  "periodo": "2026-05",
  "mwhInyectados": 38.5
}
```

#### 9.3 Reportar al CEN (privado)
```
PATCH http://localhost:8089/api/v1/inyecciones/1/reportar-cen
```

---

### 10. ms-facturacion (8090) — **Regla R4**

#### 10.1 **Emitir factura dentro del límite del PPA**
```
POST http://localhost:8090/api/v1/facturas
Authorization: Basic Auth (admin/1234)
{
  "contratoId": 1,
  "periodo": "2026-05",
  "mwhFacturados": 500.0
}
```
Esperado: `201 Created` con folio, subtotal, iva (19%) y total. La
energía consumida del contrato 1 se registra (vía WebClient).

#### 10.2 **Emitir factura que excede el PPA (R4 violada)**
```
POST http://localhost:8090/api/v1/facturas
{ "contratoId": 1, "periodo": "2026-05", "mwhFacturados": 99999.0 }
```
Esperado: `422` con `R4 violada: ... supera el saldo disponible ... MWh`.

---

### 11. ms-reportes (8091) — **Consume 3 MS vía WebClient**

#### 11.1 Listar reportes (privado)
```
GET http://localhost:8091/api/v1/reportes
Authorization: Basic Auth
```

#### 11.2 **Generar reporte CEN consolidado (privado, ADMIN)**
```
POST http://localhost:8091/api/v1/reportes
Authorization: Basic Auth (admin/1234)
{
  "tipo": "CEN",
  "periodo": "2026-04",
  "plantaId": 1
}
```
La respuesta incluye:
- `totalLecturasTelemetria` (de `ms-telemetria`)
- `inyeccionesEnPlantaPeriodo`, `mwhInyectadosPeriodo` (de `ms-inyeccion`)
- `totalContratosVigentes`, `contratosDetalle` (de `ms-contratos`)

> En los logs de `ms-reportes` se observan las **3 llamadas WebClient**.

---

### Colección Postman (importable)

Para importar rápidamente, usar este JSON mínimo y luego completar:

```json
{
  "info": { "name": "VientoSur Energia DSY1103", "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json" },
  "auth": { "type": "basic", "basic": [
    { "key": "username", "value": "admin" },
    { "key": "password", "value": "1234" }
  ]},
  "item": [
    { "name": "ms-plantas - listar", "request": { "method": "GET", "url": "http://localhost:8081/api/v1/plantas" } },
    { "name": "ms-plantas - crear", "request": { "method": "POST", "url": "http://localhost:8081/api/v1/plantas",
      "body": { "mode": "raw", "raw": "{\"nombre\":\"Parque Eolico Chiloe Norte\",\"tipoFuente\":\"EOLICA\",\"region\":\"Los Lagos\",\"comuna\":\"Quemchi\",\"latitud\":-42.1,\"longitud\":-73.4,\"capacidadInstaladaMw\":12.5}" },
      "header": [{ "key": "Content-Type", "value": "application/json" }] }
    }
  ]
}
```
*(Esta colección se puede ampliar con cada endpoint listado arriba.)*

---

## Códigos HTTP y formato de errores

Todos los errores se serializan con `ApiError` (vía `@ControllerAdvice`):

```json
{
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "R5: el tecnico 3 no esta certificado/vigente para tipo EOLICA",
  "path": "/api/v1/mantenciones",
  "timestamp": "2026-05-04T10:32:18.4521",
  "detalles": null
}
```

| Código | Cuándo |
|---|---|
| `200 OK` | GET / PUT / PATCH exitoso |
| `201 Created` | POST exitoso |
| `204 No Content` | DELETE exitoso |
| `400 Bad Request` | `MethodArgumentNotValidException` (Bean Validation) o `ConstraintViolationException`. Trae `detalles[]` con cada campo. |
| `401 Unauthorized` | no se envió `Authorization: Basic` o credenciales inválidas |
| `403 Forbidden` | autenticado pero sin rol suficiente |
| `404 Not Found` | `ResourceNotFoundException` |
| `422 Unprocessable Entity` | `BusinessException` (regla de negocio violada: R1-R5) |
| `500 Internal Server Error` | excepción inesperada |

---

## Logs estructurados (SLF4J)

Cada operación crítica registra logs en formato:

```
14:32:18.452 [http-nio-8085-exec-1] INFO  c.d.v.m.s.MantencionService - Creando orden mantencion gen=1 tipo=PREVENTIVA tecnico=1
14:32:18.460 [http-nio-8085-exec-1] INFO  c.d.v.m.c.TecnicosClient - WebClient -> ms-tecnicos GET /api/v1/tecnicos/1/elegibilidad/EOLICA
14:32:18.510 [http-nio-8085-exec-1] INFO  c.d.v.m.c.GeneradoresClient - WebClient -> ms-generadores PATCH estado=FUERA_DE_SERVICIO id=1
14:32:18.530 [http-nio-8085-exec-1] INFO  c.d.v.m.s.MantencionService - R2: generador 1 marcado FUERA_DE_SERVICIO por orden id=1
```

Niveles utilizados:
- `INFO`: creación, actualización, llamadas WebClient.
- `WARN`: validación fallida, regla de negocio violada, recurso no encontrado.
- `ERROR`: excepción inesperada o servicio remoto caído.

---

## Defensa técnica — preguntas frecuentes

**¿Por qué se eligen distintas bases de datos por microservicio?**
Para demostrar uno de los grandes beneficios de la arquitectura de
microservicios: cada MS es **dueño** de sus datos y elige el motor que
más le acomoda (PostgreSQL cloud, MySQL local, H2 in-memory o H2
file-based). En un monolito todas las tablas comparten un único motor;
en microservicios podemos optimizar caso por caso. Esto es lo que se
llama **persistencia polyglot**.

**¿Por qué `ms-reportes` usa H2 file-based si solo consolida datos?**
Aunque los datos vienen de otros 3 MS vía WebClient, el reporte
consolidado se persiste localmente en H2 file-based por dos razones:
(1) **auditoría** — el reporte CEN/SEC tiene fecha de generación y debe
poder reabrirse semanas después aunque los MS origen hayan cambiado, y
(2) **uniformidad** — todos los MS de este proyecto usan JPA +
`JpaRepository`, lo que evita introducir un patrón distinto solo para
uno. El campo `contenido` (un Map heterogéneo) se serializa a JSON
mediante un `AttributeConverter` antes de guardarse en la columna CLOB.

**¿Por qué `{noop}` y no `BCryptPasswordEncoder` en Spring Security?**
Porque la clase EA2 Clase-7 (Spring Security) usa `{noop}` para que
el alumno se concentre en la cadena de filtros sin pelear con hashing.
En producción se reemplaza por `BCryptPasswordEncoder` y un
`PasswordEncoder` bean.

**¿Por qué WebClient y no Feign?**
WebClient es la API recomendada por Spring para clientes HTTP no
bloqueantes. Permite configurar `timeouts`, `clientConnector` y headers
por defecto (`Authorization`) de forma fluida. Se usa **en modo
bloqueante (`.block()`)** porque los servicios son síncronos.

**¿Cómo se prueba que las 5 reglas funcionan?**
Cada regla tiene su escenario en la sección [Pruebas con Postman](#pruebas-con-postman):
- R1 → 3.3
- R2 → 8.2 + verificación cruzada con ms-generadores
- R3 → 8.4 (orden BLOQUEADA_POR_STOCK)
- R4 → 7.4 y 10.2 (factura rechazada)
- R5 → 8.3 (orden rechazada por técnico no certificado)

**¿Cómo agrego un campo nuevo en vivo durante la defensa?**
1. Agregar el getter/setter en `model/<Entidad>.java`.
2. Agregar la validación `@NotNull/@Pattern` en `dto/<Entidad>Dto.java`.
3. Mapearlo en `service/<Entidad>Service.crear()`.
4. Reiniciar el MS (Spring DevTools recarga en caliente).
5. Probar con Postman.

**¿Cómo agrego una validación nueva?**
En el DTO, anotar el campo con `@Min`, `@Max`, `@Pattern`, etc. Como el
controlador usa `@Valid`, la validación es automática y el
`GlobalExceptionHandler` retorna `400 Bad Request` con `detalles[]`.

**¿Dónde está la lógica de negocio?**
Exclusivamente en la capa `Service` (`*Service.java`). El controlador
solo orquesta y devuelve `ResponseEntity`; el repositorio solo accede
a datos.

**¿Cómo funciona Spring Security en el proyecto?**
Cada MS tiene su propio `SecurityConfig` con dos usuarios en memoria
(`admin` y `user`, ambos con clave `1234`) declarados con el prefijo
`{noop}` —tal como vimos en clase de Spring Security—, lo que indica
a Spring que las contraseñas van en texto plano (sin encoder). Se usa
`httpBasic` para que sea fácil de probar desde Postman. Los GET de
listado son públicos y los endpoints de modificación requieren
autenticación; algunos requieren además rol `ADMIN`.

---

## Licencia y créditos

Proyecto académico DSY1103 — DuocUC Puerto Montt — 2025.
Caso de negocio: **VientoSur Energía SpA** (caso ficticio para fines
docentes).
