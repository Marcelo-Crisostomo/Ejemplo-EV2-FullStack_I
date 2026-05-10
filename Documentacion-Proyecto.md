# Documentación de Proyecto

# Sistema de Microservicios "VientoSur Energía"

**Plataforma de gestión operacional para la industria de Energías Renovables**

---

| Campo | Valor |
|---|---|
| **Cliente** | VientoSur Energía SpA — Patagonia Chilena |
| **Proyecto** | Plataforma digital de operación (Caso 11) |
| **Asignatura** | DSY1103 — Desarrollo FullStack 1 |
| **Institución** | DuocUC, sede Puerto Montt |
| **Evaluación** | Evaluación Parcial 2 (EV2) |
| **Versión documento** | 1.0 |
| **Fecha** | Mayo 2026 |

---

## Equipo del proyecto

| Integrante | Rol | Responsabilidades |
|---|---|---|
| _Estudiante 1_ | Backend / Arquitectura | Modelado de dominio, ms-plantas, ms-generadores, ms-telemetria, ms-alertas |
| _Estudiante 2_ | Backend / Reglas de negocio | ms-mantencion, ms-tecnicos, ms-inventario, ms-contratos |
| _Estudiante 3_ | Backend / Integración | ms-inyeccion, ms-facturacion, ms-reportes, comunicación WebClient |

> Reemplazar nombres y RUT antes de la entrega oficial.

---

## 1. Resumen ejecutivo

VientoSur Energía SpA es una empresa generadora de electricidad con plantas
eólicas, fotovoltaicas e hidráulicas de pasada distribuidas en la Patagonia
chilena. La operación actual depende de planillas Excel, correos y procesos
manuales, lo que limita la trazabilidad de mantenciones, dificulta cumplir
con las exigencias del Coordinador Eléctrico Nacional (CEN) y expone a
sanciones de la Superintendencia de Electricidad y Combustibles (SEC).

Este proyecto entrega una **plataforma de microservicios** que digitaliza
los procesos críticos de la empresa: registro de plantas y generadores,
telemetría continua, programación de mantenciones, gestión de técnicos
certificados, control de inventario, contratos PPA, inyección al CEN,
facturación y reportes regulatorios. La solución se construyó sobre
**Spring Boot 3.3.5 + Java 17** y aplica el patrón **Controller → Service
→ Repository** en cada uno de sus 11 microservicios.

---

## 2. Contexto y problema de negocio

### 2.1. Cliente

VientoSur Energía SpA opera tres plantas activas:

- **Parque Eólico Punta Corona** (Ancud, Los Lagos) — 36 MW.
- **Planta Fotovoltaica Cochrane** (Aysén) — 4 MW.
- **Minicentral Río Petrohué** (Puerto Varas) — 2,5 MW.

Cuenta con un equipo de operación distribuido entre faena y oficina central,
y firma contratos de suministro a largo plazo (Power Purchase Agreements,
PPA) con clientes industriales y distribuidoras.

### 2.2. Dolor

| Dolor | Impacto |
|---|---|
| Trazabilidad débil de mantenciones | Retrasos en respuesta a fallas, pérdida de generación |
| No hay control en línea de telemetría | Datos faltantes generan multas SEC |
| Asignación manual de técnicos | Riesgo de enviar personal sin certificación vigente |
| Inventario en planilla | Mantenciones correctivas se inician sin stock |
| Cobranza desfasada | Sobreventa por encima del PPA, exposición legal |

### 2.3. Objetivo del software

Construir una plataforma que:

1. Registre y exponga los activos de generación.
2. Aplique en tiempo real las **5 reglas de negocio** acordadas con el
   cliente (R1–R5, ver sección 5).
3. Permita auditar todas las operaciones desde Postman u otra herramienta
   REST.
4. Sea base extensible para un futuro frontend o app móvil de operación.

---

## 3. Alcance

### 3.1. Incluido

- 11 microservicios REST independientes.
- Persistencia polyglot: cada MS usa el motor más adecuado a su dominio
  (PostgreSQL cloud, MySQL local, H2 en memoria/archivo, o sin BD).
- Autenticación HTTP Basic en cada microservicio.
- Comunicación entre microservicios mediante `WebClient` (Spring WebFlux).
- Validación declarativa con Bean Validation (JSR-380).
- Manejo unificado de errores con `@ControllerAdvice` y formato `ApiError`.
- Logs estructurados con SLF4J/Logback.
- Datos iniciales precargados con `@PostConstruct`.

### 3.2. Excluido (entrega futura)

- Frontend web o aplicación móvil.
- Autenticación con JWT/OAuth2 o Single Sign-On.
- Mensajería asíncrona (Kafka, RabbitMQ).
- Despliegue en contenedores Docker o Kubernetes.
- Pipeline CI/CD con GitHub Actions.

---

## 4. Stack tecnológico

| Capa | Tecnología | Versión |
|---|---|---|
| Lenguaje | Java | 17 LTS |
| Build | Apache Maven multi-módulo | 3.9 + |
| Framework | Spring Boot | 3.3.5 |
| Web REST | Spring Web | 6.1.x |
| Cliente HTTP inter-MS | Spring WebFlux + WebClient | 6.1.x |
| Seguridad | Spring Security 6 (HTTP Basic, encoder `{noop}`) | 6.3.x |
| Validación | Bean Validation + Hibernate Validator | — |
| Logs | SLF4J + Logback | — |
| Persistencia | **Polyglot** — JPA + Hibernate sobre 4 motores distintos | — |
| Pruebas funcionales | Postman | 10 + |

### Persistencia polyglot por microservicio

Una de las grandes ventajas de microservicios es que cada MS puede usar
el motor de almacenamiento que mejor le sirva. Esta es la distribución
elegida para demostrar **5 tecnologías distintas** en el mismo sistema:

| MS | Motor | Justificación |
|---|---|---|
| `ms-plantas`, `ms-generadores` | **PostgreSQL InsForge (cloud)** | Idéntico a clase EA2 Clase-1 |
| `ms-telemetria`, `ms-alertas` | **H2 in-memory** | Datos efímeros, alta frecuencia |
| `ms-mantencion`, `ms-tecnicos` | **MySQL local** | Motor relacional alternativo |
| `ms-inventario`, `ms-contratos`, `ms-inyeccion`, `ms-facturacion` | **H2 file-based** | Persistencia local sin servidor |
| `ms-reportes` | **`ConcurrentHashMap`** | Solo consolida; no necesita persistir |

Datos iniciales se cargan vía un `CommandLineRunner` por MS (clase
`config/DataLoader.java`) que verifica `repository.count() == 0` antes
de sembrar para evitar duplicados al reiniciar BDs persistentes.

> Justificación de `{noop}`: el material docente de Spring Security
> presenta el patrón mínimo con `{noop}` para que el alumno se concentre
> en la cadena de filtros. En producción se reemplazaría por
> `BCryptPasswordEncoder`.

---

## 5. Reglas de negocio

Las cinco reglas obligatorias quedaron implementadas en la capa Service de
los microservicios responsables y se invocan vía WebClient cuando
involucran a otro MS.

| Regla | Descripción | MS responsable | Endpoint clave |
|---|---|---|---|
| **R1** | Telemetría obligatoria cada 15 min. Si faltan bloques, se emite alerta y se marca el generador como `INCOMUNICACION`. | `ms-telemetria` | `GET /api/v1/telemetria/generador/{id}/continuidad` |
| **R2** | Una orden de mantención bloquea al generador (`FUERA_DE_SERVICIO`); al cerrarla vuelve a `OPERATIVO`. | `ms-mantencion` | `POST /api/v1/mantenciones`, `PATCH /{id}/cerrar` |
| **R3** | Mantención correctiva exige stock del repuesto. Si no hay, la orden queda `BLOQUEADA_POR_STOCK` y se genera solicitud de compra. | `ms-mantencion` ↔ `ms-inventario` | `POST /api/v1/inventario/reservar` |
| **R4** | Una factura nunca puede superar el saldo MWh del PPA. | `ms-facturacion` ↔ `ms-contratos` | `PATCH /api/v1/contratos/{id}/consumo` |
| **R5** | El técnico asignado debe estar certificado y vigente para el tipo de planta. | `ms-mantencion` ↔ `ms-tecnicos` | `GET /api/v1/tecnicos/{id}/elegibilidad/{tipoPlanta}` |

Cada regla tiene su escenario de prueba positivo y negativo en la
colección de Postman entregada (ver `README.md`, sección _Pruebas con
Postman_).

---

## 6. Arquitectura

### 6.1. Vista lógica

La plataforma está compuesta por **11 microservicios autónomos**, cada uno
con su propio puerto, su `SecurityFilterChain`, su `GlobalExceptionHandler`
y su **propia base de datos** (cada MS es _dueño_ de sus datos —
principio fundamental de microservicios). Los microservicios se comunican
vía HTTP mediante `WebClient` para coordinar las reglas de negocio que
cruzan más de un dominio.

```
                          ┌────────────────────┐
        Cliente Postman ──▶│   Microservicio   │── HTTP Basic ──▶ otros MS
                          │   (Spring Boot)   │
                          └────────────────────┘
                                   │
                          ┌────────┴────────┐
                          │  Capa Controller│  REST + ResponseEntity
                          ├─────────────────┤
                          │  Capa Service   │  Reglas de negocio + WebClient
                          ├─────────────────┤
                          │  Capa Repository│  ConcurrentHashMap (en memoria)
                          └─────────────────┘
```

### 6.2. Microservicios y puertos

| # | Microservicio | Puerto | Path base | Responsabilidad |
|---|---|---|---|---|
| 1 | `ms-plantas` | 8081 | `/api/v1/plantas` | CRUD de plantas / parques |
| 2 | `ms-generadores` | 8082 | `/api/v1/generadores` | CRUD de generadores y consulta de planta |
| 3 | `ms-telemetria` | 8083 | `/api/v1/telemetria` | Lecturas de potencia, R1 |
| 4 | `ms-alertas` | 8084 | `/api/v1/alertas` | Apertura y cierre de alarmas |
| 5 | `ms-mantencion` | 8085 | `/api/v1/mantenciones` | Órdenes preventivas y correctivas, R2/R3/R5 |
| 6 | `ms-tecnicos` | 8086 | `/api/v1/tecnicos` | Personal y certificaciones, validador R5 |
| 7 | `ms-inventario` | 8087 | `/api/v1/inventario` | Componentes, stock, validador R3 |
| 8 | `ms-contratos` | 8088 | `/api/v1/contratos` | Contratos PPA, validador R4 |
| 9 | `ms-inyeccion` | 8089 | `/api/v1/inyecciones` | Reportes al CEN, valida telemetría |
| 10 | `ms-facturacion` | 8090 | `/api/v1/facturas` | Emisión de facturas, aplica R4 |
| 11 | `ms-reportes` | 8091 | `/api/v1/reportes` | Reportes consolidados (consume 3 MS) |

### 6.3. Maven multi-módulo y `pom.xml` padre

El proyecto se estructura como un **Maven multi-módulo**: existe un único
`pom.xml` en la raíz del repositorio (el _parent_) y cada microservicio
tiene su propio `pom.xml` (los _hijos_), que **heredan** del padre la
configuración común.

**Beneficios de este patrón:**

- Las versiones de Spring Boot, Java y las dependencias compartidas se
  declaran una sola vez en el padre.
- Un solo comando `mvn clean install -DskipTests` desde la raíz compila
  los 11 microservicios en orden.
- Actualizar una librería se hace en un solo archivo y los 11 hijos lo
  reciben automáticamente.

**Lo que vive en el `pom.xml` padre (raíz):**

| Parte | Contenido | Por qué |
|---|---|---|
| `<packaging>pom</packaging>` | Indica que NO genera `.jar`, solo agrupa | Es un agregador |
| `<parent>` Spring Boot | `spring-boot-starter-parent 3.3.5` | Hereda gestión de versiones de Spring |
| `<modules>` | Lista de los 11 MS hijos | Maven los compila en orden |
| `<dependencies>` | Web, Validation, Security, WebFlux, Actuator, Test | Heredadas por todos los MS |

**Lo que vive en el `pom.xml` de cada hijo:**

| Parte | Contenido | Por qué |
|---|---|---|
| `<parent>` | Apunta al `viento-sur-parent` | Hereda Java 17, Spring Boot, deps comunes |
| `<artifactId>` | Nombre único del MS (`ms-plantas`, etc.) | Identificador del JAR resultante |
| `<dependencies>` específicas | Solo lo propio del MS (JPA + driver de su BD) | Polyglot: cada MS elige su motor |

**Cómo replicar este patrón en un proyecto nuevo:**

1. Crear la carpeta raíz del proyecto.
2. Copiar el `pom.xml` padre y ajustar `groupId`, `artifactId` y la lista
   de `<modules>`.
3. Por cada microservicio: crear su carpeta hija con un `pom.xml` que
   apunte al padre y declare solo sus dependencias específicas.
4. Compilar todo con `mvn clean install -DskipTests` desde la raíz.

El detalle completo de XML está en el `README.md` del proyecto, sección
_Maven multi-módulo y `pom.xml` padre_.

### 6.4. Estructura de paquetes (patrón CSR)

```
ms-<dominio>/
└── src/main/java/cl/duoc/vientosur/<dominio>/
    ├── controller/    Capa REST (recibe HTTP, devuelve ResponseEntity)
    ├── service/       Capa de negocio (orquesta reglas, llama clientes)
    ├── repository/    Interfaz JpaRepository (Spring Data JPA)
    ├── model/         Entidad JPA (@Entity, @Id, @Column)
    ├── dto/           Datos de entrada con Bean Validation
    ├── client/        WebClient hacia otros microservicios (cuando aplica)
    ├── config/        SecurityConfig, WebClientConfig, DataLoader
    └── exception/     ApiError, BusinessException, GlobalExceptionHandler
```

> Excepción: `ms-reportes` no tiene `@Entity` ni `JpaRepository`; usa
> `ConcurrentHashMap` porque solo consolida datos remotos.

---

## 7. Comunicación entre microservicios

| MS Origen | MS Destino | Endpoint consumido | Para qué |
|---|---|---|---|
| `ms-generadores` | `ms-plantas` | `GET /api/v1/plantas/{id}` | Detalle enriquecido de generador |
| `ms-telemetria` | `ms-generadores` | `GET /{id}` y `PATCH /{id}/estado` | Validar generador y marcar `INCOMUNICACION` (R1) |
| `ms-telemetria` | `ms-alertas` | `POST /api/v1/alertas` | Emitir alerta `DATOS_FALTANTES` (R1) |
| `ms-mantencion` | `ms-tecnicos` | `GET /tecnicos/{id}/elegibilidad/{tipo}` | Validar R5 |
| `ms-mantencion` | `ms-inventario` | `POST /inventario/reservar` | Validar R3 |
| `ms-mantencion` | `ms-generadores` | `PATCH /{id}/estado` | Aplicar R2 |
| `ms-inyeccion` | `ms-telemetria` | `GET /telemetria/generador/{id}` | Validar telemetría antes de inyección |
| `ms-facturacion` | `ms-contratos` | `GET /{id}` y `PATCH /{id}/consumo` | Validar y registrar consumo (R4) |
| `ms-reportes` | `ms-telemetria`, `ms-inyeccion`, `ms-contratos` | varios `GET` | Consolidación regulatoria |

Cada cliente HTTP (`*Client.java`) encapsula la llamada y aplica
**graceful degradation**: si el microservicio remoto no responde, el
cliente devuelve un valor vacío o `null` y el `Service` decide cómo
reaccionar (típicamente lanza `BusinessException` traducida a HTTP 422).

---

## 8. Seguridad

### 8.1. Modelo

- Cada microservicio configura su propio `SecurityFilterChain`.
- Autenticación HTTP Basic con dos usuarios en memoria.
- Las contraseñas viajan con prefijo `{noop}` (texto plano), patrón
  introducido en clase de Spring Security para fines didácticos.

### 8.2. Usuarios

| Usuario | Contraseña | Roles |
|---|---|---|
| `admin` | `1234` | `ROLE_ADMIN`, `ROLE_USER` |
| `user`  | `1234` | `ROLE_USER` |

### 8.3. Política general

| Tipo de endpoint | Acceso |
|---|---|
| `GET /api/v1/<recurso>/**` | Público (lectura libre) |
| `POST/PUT/PATCH/DELETE` | Requiere autenticación |
| Endpoints sensibles (`ms-facturacion`, `ms-reportes`) | Requieren rol `ADMIN` |
| Endpoints inter-MS de R5 (`/elegibilidad`, `/certificacion-vigente`) | Públicos para facilitar la integración |
| `/actuator/health`, `/actuator/info` | Públicos para healthchecks |

### 8.4. Comunicación entre microservicios

Los `WebClient` configurados en cada `WebClientConfig` viajan con el
header `Authorization: Basic admin:1234` por defecto, lo que permite que
las llamadas inter-MS atraviesen sin problemas la cadena de seguridad
del MS destino.

---

## 9. Manejo de errores

Todos los microservicios devuelven una respuesta unificada en caso de
error mediante el objeto `ApiError`:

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

| Código | Cuándo se emite |
|---|---|
| `200 OK` | GET / PUT / PATCH exitoso |
| `201 Created` | POST exitoso |
| `204 No Content` | DELETE exitoso |
| `400 Bad Request` | Falla de validación (`MethodArgumentNotValidException`) |
| `401 Unauthorized` | Falta auth o credenciales inválidas |
| `403 Forbidden` | Autenticado pero sin rol suficiente |
| `404 Not Found` | `ResourceNotFoundException` |
| `422 Unprocessable Entity` | Regla de negocio violada (`BusinessException`) |
| `500 Internal Server Error` | Excepción inesperada (catch-all) |

El centralizador es la clase `GlobalExceptionHandler` (anotada con
`@ControllerAdvice`), una por microservicio.

---

## 10. Logs

Cada operación crítica registra mensajes vía SLF4J en formato:

```
14:32:18.452 [http-nio-8085-exec-1] INFO  c.d.v.m.s.MantencionService - Creando orden gen=1 tipo=PREVENTIVA tecnico=1
14:32:18.460 [http-nio-8085-exec-1] INFO  c.d.v.m.c.TecnicosClient - WebClient -> ms-tecnicos GET /api/v1/tecnicos/1/elegibilidad/EOLICA
14:32:18.510 [http-nio-8085-exec-1] INFO  c.d.v.m.c.GeneradoresClient - WebClient -> ms-generadores PATCH estado=FUERA_DE_SERVICIO id=1
14:32:18.530 [http-nio-8085-exec-1] INFO  c.d.v.m.s.MantencionService - R2: generador 1 marcado FUERA_DE_SERVICIO por orden id=1
```

Niveles utilizados:

- `INFO`: creación, actualización, llamadas inter-MS.
- `WARN`: validación fallida, regla de negocio violada.
- `ERROR`: excepción inesperada o microservicio remoto caído.

---

## 11. Plan de pruebas

Ver `README.md` (sección _Pruebas con Postman_) para los **escenarios
positivos y negativos** por microservicio. La estrategia es:

1. **Por capa**: cada `Service` tiene su lógica probada manualmente con
   Postman. Los `Controller` se prueban llamando al endpoint y
   verificando el código HTTP y el JSON.
2. **Por regla de negocio**: para cada R1–R5 hay un caso "se cumple" y
   un caso "se viola" que debe responder `422`.
3. **Por seguridad**: cada endpoint protegido se prueba sin auth
   (`401`), con auth incorrecta (`401`), con rol insuficiente (`403`)
   y con rol correcto (`200/201/204`).

---

## 12. Despliegue local

### 12.1. Requisitos

| Herramienta | Mínimo |
|---|---|
| JDK | 17 + |
| Maven | 3.9 + |
| Postman | 10 + |
| Puertos libres | 8081 – 8091 |

### 12.2. Compilación

Desde la raíz del proyecto:

```
mvn clean install -DskipTests
```

### 12.3. Ejecución (orden recomendado)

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

Cada microservicio se levanta con `mvn spring-boot:run` desde su carpeta o
con `java -jar target/<artifact>-1.0.0.jar`.

### 12.4. Verificación

```
curl http://localhost:8081/actuator/health
# {"status":"UP"}
```

---

## 13. Limitaciones conocidas y mejoras futuras

| Limitación | Impacto | Mejora propuesta |
|---|---|---|
| Credenciales de BD hardcoded en `application.properties` | Riesgo si el repo es público | Mover a variables de entorno o a un vault (HashiCorp Vault, AWS Secrets) |
| Contraseñas con `{noop}` en Spring Security | No apto para producción | Reemplazar por `BCryptPasswordEncoder` y JWT |
| Comunicación síncrona via WebClient | Acoplamiento temporal entre MS | Introducir mensajería (Kafka/RabbitMQ) para eventos de dominio |
| Sin contenedores | Despliegue manual MS por MS | Crear `Dockerfile` por MS y `docker-compose.yml` |
| Sin CI/CD | Pruebas manuales | Configurar GitHub Actions con `mvn test` |
| Sin frontend | Solo Postman | Cliente web React/Angular consumiendo la API |
| InsForge cloud compartido | Rate limit y datos cruzados con otros equipos | Cada equipo provisiona su propio PostgreSQL (Supabase, Render, Railway) |

---

## 14. Glosario

| Término | Definición |
|---|---|
| **CEN** | Coordinador Eléctrico Nacional, regulador del despacho eléctrico en Chile |
| **SEC** | Superintendencia de Electricidad y Combustibles |
| **PPA** | Power Purchase Agreement, contrato de suministro a largo plazo |
| **MS** | Microservicio |
| **CSR** | Patrón Controller-Service-Repository |
| **DTO** | Data Transfer Object, objeto de entrada con validaciones |
| **MWh** | Megawatt-hora, unidad de energía |
| **WebClient** | Cliente HTTP reactivo de Spring (reemplazo de RestTemplate) |
| **Bean Validation** | Estándar JSR-380 de validación con anotaciones |

---

## 15. Anexos

### Anexo A — Mapa de endpoints completo

Ver `README.md` del proyecto, secciones _Microservicios y puertos_ y
_Pruebas con Postman_.

### Anexo B — Estructura del repositorio

```
viento-sur-energia/
├── pom.xml                       (proyecto padre Maven multi-módulo)
├── README.md                     (guía técnica para correr y probar)
├── Documentacion-Proyecto.md     (este documento)
├── ms-plantas/                   …
├── ms-generadores/               …
├── ms-telemetria/                …
├── ms-alertas/                   …
├── ms-mantencion/                …
├── ms-tecnicos/                  …
├── ms-inventario/                …
├── ms-contratos/                 …
├── ms-inyeccion/                 …
├── ms-facturacion/               …
└── ms-reportes/                  …
```

### Anexo C — Cómo convertir este documento a Word

1. Abrir Microsoft Word.
2. Menú **Archivo → Abrir → Examinar**, seleccionar
   `Documentacion-Proyecto.md`.
3. Word importa el formato Markdown automáticamente.
4. Aplicar la plantilla institucional (logo Duoc, portada, índice).
5. **Archivo → Guardar como** y elegir `Documento de Word (*.docx)`.

Alternativa con `pandoc`:

```
pandoc Documentacion-Proyecto.md -o Documentacion-Proyecto.docx
```

---

_Fin del documento._
