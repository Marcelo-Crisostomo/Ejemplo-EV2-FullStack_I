# Guía Completa para Estudiantes — Proyecto Microservicios

> **DSY1103 — Desarrollo FullStack 1 — Evaluación Parcial 2 (45%)**
> Encargo con Defensa Técnica — Arquitectura de Microservicios con Spring Boot
>
> Esta guía te llevará **paso a paso desde cero hasta la defensa técnica**.
> Léela completa antes de escribir una sola línea de código. Vuelve a ella
> cada vez que te bloquees. Está pensada como un mapa: si te pierdes, regresa
> al checklist y mira en qué fase estás.

---

## Tabla de contenido

0. [Antes de empezar — mentalidad y reglas del juego](#0-antes-de-empezar)
1. [Fase 1 — Comprender tu caso de negocio](#fase-1--comprender-tu-caso-de-negocio)
2. [Fase 2 — Diseñar tu arquitectura de microservicios](#fase-2--diseñar-tu-arquitectura-de-microservicios)
3. [Fase 3 — Preparar el entorno de desarrollo](#fase-3--preparar-el-entorno-de-desarrollo)
4. [Fase 4 — Crear la estructura del proyecto](#fase-4--crear-la-estructura-del-proyecto)
5. [Fase 5 — Implementar el primer microservicio (CRUD base)](#fase-5--implementar-el-primer-microservicio-crud-base)
6. [Fase 6 — Replicar el patrón en los demás microservicios](#fase-6--replicar-el-patrón-en-los-demás-microservicios)
7. [Fase 7 — Comunicación entre microservicios (WebClient / Feign)](#fase-7--comunicación-entre-microservicios)
8. [Fase 8 — Validaciones, excepciones y logs](#fase-8--validaciones-excepciones-y-logs)
9. [Fase 9 — Pruebas con Postman](#fase-9--pruebas-con-postman)
10. [Fase 10 — Git, colaboración y Trello](#fase-10--git-colaboración-y-trello)
11. [Fase 11 — README y entrega final](#fase-11--readme-y-entrega-final)
12. [Fase 12 — Preparar la defensa técnica](#fase-12--preparar-la-defensa-técnica)
13. [Checklist final de la rúbrica](#checklist-final-de-la-rúbrica)
14. [Errores comunes y cómo evitarlos](#errores-comunes-y-cómo-evitarlos)
15. [Recursos recomendados](#recursos-recomendados)

---

## 0. Antes de empezar

### Lo más importante que debes entender

1. **La defensa es individual.** Aunque el proyecto se entrega en grupo, la
   nota la pone el profesor según lo que **TÚ** demuestres saber. No basta
   con que tu compañero lo construya — debes poder explicar cada línea,
   modificar código en vivo y ejecutar la app sin dudar.
2. **Si un recurso no está implementado en el código, ese ítem se califica
   con 0 inmediatamente.** No mientas en el README ni prometas funcionalidades
   que no existen. Es preferible entregar 10 microservicios funcionando que
   15 a medias.
3. **Cualquier modificación al repositorio después de la fecha de entrega
   genera un 1.0 automático para todo el equipo.** Cierra el desarrollo a
   tiempo. Etiqueta el commit final con un tag.
4. **No se permite IA durante la defensa.** Practica explicar tu código en
   voz alta. Si solo entiendes lo que escribió un asistente, vas a fallar.

### Mentalidad para tener éxito

- **Empieza simple, itera rápido.** Un microservicio que funciona vale más
  que diez bocetos.
- **No copies y pegues sin entender.** Cada anotación, cada línea de
  configuración debes saber por qué está ahí.
- **Trabaja con tu equipo desde el día 1.** No dejen para la última semana.
- **Falla rápido, aprende rápido.** Cuando algo no compile, lee el error
  completo antes de buscar en Google.

---

## Fase 1 — Comprender tu caso de negocio

**Objetivo:** entender qué problema resuelves antes de escribir código.

### Paso 1.1 — Lee tu caso 3 veces

La primera vez para entender el panorama general. La segunda subrayando
los **sustantivos** (entidades del dominio: cliente, producto, factura,
generador, planta…). La tercera subrayando los **verbos** (acciones que
el sistema debe permitir: registrar, validar, calcular, notificar…).

### Paso 1.2 — Construye un glosario del dominio

Anota en una hoja:
- **Entidades:** las cosas que vas a almacenar (ej: `Planta`, `Generador`,
  `Lectura`, `Factura`).
- **Atributos clave** de cada entidad.
- **Relaciones** entre entidades (una planta tiene muchos generadores;
  un contrato pertenece a un cliente; etc.).
- **Reglas de negocio:** restricciones que el sistema debe hacer cumplir
  (ej: "no se puede facturar más MWh de los que el contrato permite").

> Ejemplo concreto del proyecto de referencia VientoSur:
> - Entidades: `Planta`, `Generador`, `Lectura`, `Alerta`, `Mantencion`,
>   `Tecnico`, `Componente`, `Contrato`, `Inyeccion`, `Factura`, `Reporte`.
> - Reglas: R1 (telemetría cada 15 min), R2 (mantención bloquea generador),
>   R3 (repuesto obligatorio), R4 (no superar contrato PPA), R5 (técnico
>   certificado por tipo de planta).

### Paso 1.3 — Define los flujos de negocio principales

Dibuja en una pizarra (o en draw.io / Excalidraw) los **3 a 5 flujos
más importantes** del dominio. Por ejemplo:

> Cliente compra → se genera contrato → llegan lecturas → se genera factura
> → si excede el límite, se rechaza.

Cada flujo te va a indicar qué microservicios deben **comunicarse entre sí**.

### Checklist Fase 1

- [ ] Leí el caso completo al menos 3 veces.
- [ ] Tengo un glosario escrito con entidades, atributos y relaciones.
- [ ] Identifiqué al menos 3 reglas de negocio del dominio.
- [ ] Dibujé los flujos principales del sistema.
- [ ] Compartí el análisis con mi equipo y todos están de acuerdo.

---

## Fase 2 — Diseñar tu arquitectura de microservicios

**Objetivo:** decidir cuántos microservicios tendrás, qué hace cada uno
y cómo se comunican. **No saltes esta fase.** Diseñar mal aquí significa
reescribir todo después.

### Paso 2.1 — Aplica el principio de responsabilidad única

Cada microservicio debe hacer **una cosa y hacerla bien**. Una buena
heurística: si tuvieras que explicar tu MS en una sola frase, ¿puedes?

> "ms-plantas se encarga del CRUD de plantas energéticas." ✓
> "ms-todo gestiona plantas, generadores, facturas y reportes." ✗

### Paso 2.2 — Define tus 10+ microservicios

La rúbrica exige **mínimo 10**. Para llegar a esa cifra:
- Un MS por cada **agregado del dominio** (grupo de entidades muy ligadas).
- Un MS por cada **proceso transversal** (facturación, reportes,
  notificaciones, autenticación si aplica).
- Un MS de **consolidación** que consuma datos de varios otros (este es
  ideal para demostrar la comunicación inter-MS).

### Paso 2.3 — Asigna puerto y path base a cada uno

Convención recomendada:

| Microservicio | Puerto | Path base |
|---|---|---|
| `ms-entidad-1` | 8081 | `/api/v1/entidad-1` |
| `ms-entidad-2` | 8082 | `/api/v1/entidad-2` |
| `ms-entidad-3` | 8083 | `/api/v1/entidad-3` |
| ... | ... | ... |

Esto evita colisiones cuando levantes todos a la vez.

### Paso 2.4 — Diagrama de comunicación

Dibuja flechas: ¿quién consume a quién? Ejemplo:

```
ms-facturacion ───► ms-contratos    (verificar saldo antes de facturar)
ms-mantencion  ───► ms-tecnicos     (verificar certificación)
ms-mantencion  ───► ms-inventario   (reservar repuesto)
ms-reportes    ───► ms-A, ms-B, ms-C (consolidar datos de varios MS)
```

Identifica al menos **un MS que consuma a 2 o 3 otros**: es el ejemplo
estrella para la defensa.

### Paso 2.5 — Modelo relacional por microservicio

Cada MS tiene **su propia base de datos** (puede ser H2, PostgreSQL o
estructuras en memoria si así lo indica el docente). Dibuja un diagrama
ER por microservicio. Define:
- Claves primarias (`@Id`).
- Claves foráneas y relaciones (`@OneToMany`, `@ManyToOne`).
- Campos obligatorios y opcionales.
- Validaciones por campo (formato, longitud, rango).

### Checklist Fase 2

- [ ] Tengo una tabla con **mínimo 10 microservicios** listados.
- [ ] Cada microservicio tiene una responsabilidad clara y única.
- [ ] Asigné puerto único y path base único a cada uno.
- [ ] Tengo un diagrama de comunicación (quién consume a quién).
- [ ] Identifiqué el MS de consolidación (consume ≥2 otros MS).
- [ ] Diseñé el modelo de datos de cada microservicio.

---

## Fase 3 — Preparar el entorno de desarrollo

### Paso 3.1 — Instalar herramientas

| Herramienta | Versión mínima | Verifica con |
|---|---|---|
| JDK | 17+ | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Git | 2.30+ | `git --version` |
| IntelliJ IDEA o VS Code | última | — |
| Postman | 10+ | — |

### Paso 3.2 — Crear cuentas y repositorios

- **GitHub:** repositorio **público** con acceso al docente y a todos
  los miembros del equipo.
- **Trello (o Jira/Notion):** tablero con columnas `Backlog`, `En curso`,
  `En revisión`, `Hecho`. Comparte el link en el README.
- **Postman:** crea un workspace compartido del equipo.

### Paso 3.3 — Configura tu IDE

- Instala el plugin **Lombok** (si lo vas a usar) en IntelliJ.
- Activa **Annotation Processing** en `Settings → Build → Compiler`.
- Configura el formateador de código del equipo (mismo estilo para todos).

### Checklist Fase 3

- [ ] JDK 17+ instalado y `java -version` lo confirma.
- [ ] Maven 3.9+ instalado y `mvn -v` lo confirma.
- [ ] Repositorio GitHub creado, público, con todos los integrantes.
- [ ] Tablero de tareas creado y compartido.
- [ ] IDE configurado igual para todo el equipo.

---

## Fase 4 — Crear la estructura del proyecto

### Paso 4.1 — Decide: monorepo multi-módulo o repositorios separados

**Recomendado para este encargo: monorepo multi-módulo Maven.** Más fácil
de compilar, versionar y mostrar en la defensa. Estructura:

```
mi-proyecto/                          ← raíz del repo
├── pom.xml                           ← POM padre (parent)
├── README.md
├── .gitignore
├── ms-entidad-1/                     ← módulo 1
│   ├── pom.xml
│   └── src/main/java/cl/duoc/...
├── ms-entidad-2/                     ← módulo 2
│   ├── pom.xml
│   └── src/main/java/cl/duoc/...
├── ms-entidad-3/
└── ...
```

### Paso 4.2 — POM padre

El `pom.xml` raíz declara:
- `<packaging>pom</packaging>` (es un padre, no un JAR).
- `<modules>` con cada microservicio listado.
- `<dependencyManagement>` con versiones compartidas (Spring Boot, Spring
  Cloud, Lombok, etc.) para que todos los hijos usen lo mismo.
- `<properties>` con la versión de Java y de Spring Boot.

### Paso 4.3 — POM por microservicio

Cada `ms-xxx/pom.xml` declara como `<parent>` el POM raíz, y agrega solo
las dependencias que ese MS necesita. Dependencias típicas:

- `spring-boot-starter-web` → endpoints REST.
- `spring-boot-starter-data-jpa` → persistencia con JPA.
- `spring-boot-starter-validation` → Bean Validation (JSR-380).
- `spring-boot-starter-webflux` → para WebClient (si comunica con otros MS).
- `spring-boot-starter-actuator` → endpoints de salud.
- `spring-boot-starter-security` → autenticación (si la requiere tu caso).
- `com.h2database:h2` o `org.postgresql:postgresql` → motor BD.
- `org.projectlombok:lombok` → opcional, para reducir boilerplate.

### Paso 4.4 — Estructura de paquetes (Patrón CSR)

**Esta es la estructura que la rúbrica exige.** Aplícala en TODOS tus
microservicios sin excepción:

```
ms-entidad-1/src/main/java/cl/duoc/miproyecto/entidad1/
├── MsEntidad1Application.java     ← clase main con @SpringBootApplication
├── controller/                    ← capa de presentación (REST)
│   └── EntidadController.java     ← @RestController, recibe HTTP, retorna JSON
├── service/                       ← capa de negocio
│   └── EntidadService.java        ← @Service, lógica del dominio, reglas
├── repository/                    ← capa de datos
│   └── EntidadRepository.java     ← interfaz que extiende JpaRepository
├── model/                         ← entidades del dominio
│   └── Entidad.java               ← @Entity, @Id, @Column, relaciones
├── dto/                           ← objetos de transferencia
│   └── EntidadDto.java            ← @NotBlank, @Email, @Min, etc.
├── exception/                     ← manejo centralizado de errores
│   ├── ApiError.java              ← formato de error JSON
│   ├── BusinessException.java     ← excepciones de reglas de negocio
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java ← @ControllerAdvice
├── client/                        ← clientes WebClient/Feign (si aplica)
│   └── OtroMsClient.java
└── config/                        ← configuración (Security, WebClient, etc.)
    ├── SecurityConfig.java
    └── WebClientConfig.java
```

> **Regla de oro del patrón CSR:**
> - Controller **NO** tiene lógica de negocio. Solo recibe, valida con
>   `@Valid`, llama al Service y retorna `ResponseEntity`.
> - Service **NO** sabe nada de HTTP. Recibe DTOs/objetos de dominio,
>   aplica reglas, llama a Repository, retorna objetos.
> - Repository **NO** sabe nada de HTTP ni de reglas de negocio.
>   Solo consulta y persiste.
>
> Si encuentras `repository.save()` dentro del Controller, está mal.
> Si encuentras `request.getHeader()` dentro del Service, está mal.

### Paso 4.5 — `application.properties` por microservicio

Ubicación: `ms-entidad-1/src/main/resources/application.properties`

Contenido típico:
```
server.port=8081
spring.application.name=ms-entidad-1

# Datasource (ejemplo H2)
spring.datasource.url=jdbc:h2:mem:entidad1db
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
spring.jpa.show-sql=true

# H2 console (útil para inspeccionar la BD en dev)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Logs
logging.level.cl.duoc=INFO
logging.level.org.springframework.web=INFO
```

### Checklist Fase 4

- [ ] Carpeta raíz creada con POM padre y `<packaging>pom</packaging>`.
- [ ] POM padre lista todos los módulos en `<modules>`.
- [ ] Cada microservicio tiene su carpeta y su POM hijo.
- [ ] Estructura de paquetes CSR creada en TODOS los MS.
- [ ] Cada MS tiene su `application.properties` con puerto único.
- [ ] `mvn clean install -DskipTests` compila el proyecto completo sin errores.

---

## Fase 5 — Implementar el primer microservicio (CRUD base)

> **Estrategia recomendada:** construye un microservicio completo de
> punta a punta antes de empezar el segundo. Te dará una plantilla
> mental y técnica para replicar.

Vas a construir `ms-entidad-1` capa por capa, en este orden:
**Model → Repository → DTO → Service → Controller → ExceptionHandler.**

### Paso 5.1 — Define la entidad (capa Model)

Archivo: `model/Entidad.java`

- Anota la clase con `@Entity` y `@Table(name="...")`.
- Declara el id con `@Id` y `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- Cada campo tiene `@Column` con `nullable`, `length`, `unique` según corresponda.
- Las relaciones usan `@OneToMany`, `@ManyToOne`, `@JoinColumn`.
- Los enums usan `@Enumerated(EnumType.STRING)` (NUNCA `ORDINAL`).
- Constructores, getters y setters (o usa Lombok con `@Data`).

> **Importante:** las anotaciones de validación (`@NotNull`, `@Min`)
> NO van en la entidad. Van en el DTO. La entidad solo describe la BD.

### Paso 5.2 — Define el repositorio (capa Repository)

Archivo: `repository/EntidadRepository.java`

- Es una **interfaz** que extiende `JpaRepository<Entidad, Long>`.
- Spring Data te regala `save()`, `findById()`, `findAll()`, `deleteById()`.
- Si necesitas búsquedas custom, declara métodos siguiendo la convención
  de nombres: `findByNombreContaining(String texto)`,
  `findByEstadoAndFechaGreaterThan(...)`.

### Paso 5.3 — Define el DTO (capa DTO)

Archivo: `dto/EntidadDto.java`

Aquí van **todas las validaciones de Bean Validation (JSR-380)**:

| Anotación | Para qué sirve |
|---|---|
| `@NotNull` | el campo no puede ser null |
| `@NotBlank` | string no nulo y no vacío |
| `@Size(min=, max=)` | longitud de string o tamaño de colección |
| `@Min`, `@Max` | rango numérico |
| `@Positive`, `@PositiveOrZero` | valor positivo |
| `@Email` | formato email |
| `@Pattern(regexp="...")` | regex custom (ej: RUT chileno) |
| `@Past`, `@Future` | fecha en pasado/futuro |
| `@Valid` (en campos anidados) | valida también el objeto interno |

**Por qué separar DTO y Entity:**
1. Evitas exponer en la API campos internos (id auto-generado, timestamps).
2. Puedes recibir un payload con campos distintos a los de la BD.
3. Aplicas validaciones a la entrada sin contaminar la entidad.

### Paso 5.4 — Define el servicio (capa Service)

Archivo: `service/EntidadService.java`

- Anota con `@Service`.
- Inyecta `EntidadRepository` por **constructor** (no `@Autowired` en campo —
  está desaconsejado).
- Implementa los métodos: `crear`, `buscarPorId`, `listar`, `actualizar`,
  `eliminar`.
- **Aquí va la lógica de negocio:** validar que un valor es único, calcular
  totales, aplicar las reglas R1, R2, etc.
- Lanza excepciones de dominio: `ResourceNotFoundException`,
  `BusinessException`. **NO lances `RuntimeException` genéricas.**
- Loguea eventos importantes con SLF4J: `log.info(...)`, `log.warn(...)`.

### Paso 5.5 — Define el controlador (capa Controller)

Archivo: `controller/EntidadController.java`

- Anota con `@RestController` y `@RequestMapping("/api/v1/entidades")`.
- Inyecta el `Service` por constructor.
- Cada método retorna `ResponseEntity<Algo>` con código HTTP correcto:

| Método HTTP | Anotación | Código de éxito |
|---|---|---|
| Listar | `@GetMapping` | 200 OK |
| Buscar por id | `@GetMapping("/{id}")` | 200 OK |
| Crear | `@PostMapping` | 201 Created |
| Actualizar | `@PutMapping("/{id}")` | 200 OK |
| Actualización parcial | `@PatchMapping("/{id}")` | 200 OK |
| Eliminar | `@DeleteMapping("/{id}")` | 204 No Content |

- En el body de POST/PUT usa `@Valid @RequestBody EntidadDto dto`.
- Para path: `@PathVariable Long id`.
- Para query: `@RequestParam String filtro`.

> **Regla de oro:** un método del controlador no debería superar las 5
> líneas. Si tiene `if`, ciclos o lógica, esa lógica va al Service.

### Paso 5.6 — Define el manejo de excepciones

Archivo: `exception/GlobalExceptionHandler.java`

- Anota con `@RestControllerAdvice`.
- Por cada excepción, declara un método con `@ExceptionHandler(MiExcepcion.class)`
  que retorne `ResponseEntity<ApiError>` con el código HTTP correcto:

| Excepción | Código HTTP |
|---|---|
| `ResourceNotFoundException` | 404 Not Found |
| `BusinessException` | 422 Unprocessable Entity |
| `MethodArgumentNotValidException` (Bean Validation) | 400 Bad Request |
| `ConstraintViolationException` | 400 Bad Request |
| `Exception` (genérica) | 500 Internal Server Error |

Archivo: `exception/ApiError.java` — clase con campos `status`, `error`,
`message`, `path`, `timestamp`, `detalles`.

### Paso 5.7 — Probarlo end-to-end con Postman

Antes de escribir el siguiente microservicio:
1. `mvn spring-boot:run` en `ms-entidad-1`.
2. Crear un registro: `POST /api/v1/entidades` → debe retornar 201.
3. Listar: `GET /api/v1/entidades` → debe retornar el registro.
4. Forzar validación: enviar campo vacío → debe retornar 400 con detalles.
5. Buscar id inexistente: `GET /api/v1/entidades/9999` → debe retornar 404.
6. Eliminar y volver a buscar → debe retornar 404.

**Si los 6 pasos funcionan, ya tienes la plantilla. Felicítate.**

### Checklist Fase 5

- [ ] Entidad creada con `@Entity` y relaciones bien declaradas.
- [ ] Repositorio extiende `JpaRepository`.
- [ ] DTO tiene validaciones Bean Validation en todos los campos relevantes.
- [ ] Servicio contiene la lógica de negocio (sin código en el Controller).
- [ ] Controlador retorna `ResponseEntity` con códigos HTTP correctos.
- [ ] `GlobalExceptionHandler` cubre 404, 400, 422 y 500.
- [ ] Probé los 6 escenarios anteriores con Postman y funcionan.
- [ ] Hay `log.info` en creación y `log.warn` en errores de negocio.

---

## Fase 6 — Replicar el patrón en los demás microservicios

Ahora repite la Fase 5 para cada uno de los otros 9+ microservicios.

### Tips para no morir en el intento

1. **Copia y adapta**, no reinventes. Tu primer MS es la plantilla.
2. **Cambia siempre:** nombre del paquete, puerto en `application.properties`,
   path base, nombre de la BD.
3. **Trabaja en paralelo con tu equipo.** Repártanse los MS por afinidad
   (cada uno toma 3-4) pero hagan **code review** entre ustedes.
4. **Commit frecuente:** un commit por capa que terminas. No hagas
   commits de "muchos cambios" que nadie pueda revisar.
5. **Mantén la BD inicial poblada:** usa `@PostConstruct` en el Repository
   o un `data.sql` para tener datos de ejemplo al arrancar. Esto
   acelera muchísimo las pruebas y la defensa.

### Checklist Fase 6

- [ ] Tengo **mínimo 10 microservicios** funcionando individualmente.
- [ ] Cada uno aplica el patrón CSR sin mezclar capas.
- [ ] Cada uno tiene `application.properties` con puerto único.
- [ ] Cada uno tiene su `GlobalExceptionHandler`.
- [ ] Cada uno tiene datos iniciales para probar al arranque.
- [ ] Todos compilan con `mvn clean install`.

---

## Fase 7 — Comunicación entre microservicios

**Esta es una de las partes más importantes** y de mayor peso en la
rúbrica (≥17% solo en defensa). No la dejes para el final.

### Paso 7.1 — Elige tu cliente HTTP

Tienes dos opciones aceptadas por la rúbrica:

| Opción | Pros | Contras |
|---|---|---|
| **WebClient** (Spring WebFlux) | Moderno, recomendado por Spring, soporta async | Sintaxis fluida más larga |
| **Feign Client** (Spring Cloud) | Declarativo, parece una interfaz Java | Requiere dependencia extra |

> Recomendación: **WebClient** si tu proyecto no usa Spring Cloud;
> **Feign** si ya lo usas. **Elige uno y mantenlo en todo el proyecto.**

### Paso 7.2 — Configurar WebClient

Crea `config/WebClientConfig.java` con un `@Bean WebClient` que tenga:
- `baseUrl` configurable por `application.properties`.
- Timeout de conexión y respuesta (5 segundos típicamente).
- Headers por defecto (Content-Type JSON, Authorization si aplica).

### Paso 7.3 — Crear un cliente por cada MS remoto

Archivo: `client/OtroMsClient.java`

- Es un `@Component` que recibe el `WebClient` por constructor.
- Cada método representa un endpoint remoto: `obtenerPorId(Long id)`,
  `notificar(...)`, etc.
- Llamada típica:

```
webClient.get()
  .uri("/api/v1/recurso/{id}", id)
  .retrieve()
  .onStatus(HttpStatusCode::is4xxClientError, resp -> ...)
  .onStatus(HttpStatusCode::is5xxServerError, resp -> ...)
  .bodyToMono(RespuestaDto.class)
  .block();
```

### Paso 7.4 — Manejo de errores en la comunicación

**Esto es lo que más se evalúa.** Tu cliente debe:
- Detectar timeouts y traducirlos a una excepción del dominio.
- Detectar 4xx remotos y decidir: ¿es un error de negocio (lanzar
  `BusinessException`)? ¿O una situación esperable (devolver vacío)?
- Detectar 5xx remotos y loguear `error`, decidir si interrumpir el
  flujo o continuar gracefully (en MS de consolidación, es preferible
  continuar con datos parciales).
- **Nunca** dejes que una excepción de WebClient suba sin transformar.

### Paso 7.5 — Validar datos recibidos

Cuando recibas datos de otro MS, **valídalos** antes de usarlos.
No asumas que el MS remoto siempre devuelve datos consistentes.
Comprueba que los campos clave no son null antes de leerlos.

### Paso 7.6 — Implementar el MS de consolidación

Es el más vistoso para la defensa. Diseña un endpoint que:
1. Llame a 3 microservicios distintos vía WebClient.
2. Combine los datos en una respuesta unificada.
3. Loguee cada llamada con SLF4J.
4. Maneje el caso "uno de los 3 está caído" sin romperse.

### Checklist Fase 7

- [ ] Elegí WebClient o Feign y lo uso consistentemente.
- [ ] Cada MS que llama a otro tiene su `client/` package.
- [ ] Configuré timeouts en mis clientes.
- [ ] Manejo errores 4xx y 5xx de forma controlada.
- [ ] Tengo al menos un MS que consume **2 o 3** otros MS.
- [ ] Probé el flujo completo: levantar todos los MS y hacer una
      llamada que dispare las comunicaciones internas.

---

## Fase 8 — Validaciones, excepciones y logs

### Paso 8.1 — Validaciones (peso 3% en rúbrica)

- Todos los DTOs de entrada con `@Valid` en el controlador.
- Cada campo del DTO con la anotación adecuada.
- Mensajes personalizados: `@NotBlank(message="El nombre es obligatorio")`.
- En el `GlobalExceptionHandler`, captura `MethodArgumentNotValidException`
  y arma un `ApiError` con la lista de campos fallidos en `detalles`.

### Paso 8.2 — Excepciones (peso 3% grupal + 13% defensa)

- Crea **al menos 2 excepciones propias**: `BusinessException` (HTTP 422)
  y `ResourceNotFoundException` (HTTP 404).
- Lanza estas excepciones desde el Service, NO desde el Controller.
- Captura cada una en `@ControllerAdvice`.
- En la defensa te van a pedir **agregar una excepción nueva en vivo**.
  Practica el flujo: crear clase → lanzarla en el service → capturarla
  en el handler → probar con Postman.

### Paso 8.3 — Logs estructurados con SLF4J (peso 2% grupal + 7% defensa)

- En cada clase usa: `private static final Logger log = LoggerFactory.getLogger(MiClase.class);`
- O si usas Lombok: `@Slf4j` arriba de la clase.
- Loguea en estos puntos clave:

| Nivel | Cuándo |
|---|---|
| `INFO` | Operación exitosa: creación, actualización, llamada WebClient OK |
| `WARN` | Validación fallida, recurso no encontrado, regla de negocio violada |
| `ERROR` | Excepción inesperada, MS remoto caído |
| `DEBUG` | Detalles internos (no abuses, queda muy ruidoso) |

- Mensaje útil: `log.info("Creando entidad id={} usuario={}", id, usuario)`.
  **Usa parámetros con `{}`, no concatenación de strings.**

### Checklist Fase 8

- [ ] Todos los DTOs de entrada tienen Bean Validation.
- [ ] El Controller usa `@Valid` en cada `@RequestBody`.
- [ ] Tengo `BusinessException` y `ResourceNotFoundException` propias.
- [ ] `GlobalExceptionHandler` cubre todas las excepciones que lanzo.
- [ ] Cada Service tiene logs en INFO/WARN/ERROR según corresponda.
- [ ] Los logs usan `{}` parametrizado, no concatenación.

---

## Fase 9 — Pruebas con Postman

### Paso 9.1 — Crea una colección por microservicio

En Postman crea una colección "Mi Proyecto MS" y dentro carpetas:
- `ms-entidad-1`
- `ms-entidad-2`
- `Flujos integrados` ← aquí van las pruebas que tocan varios MS

Por cada endpoint crea un request. Guarda **al menos un request de éxito
y uno de error** por cada uno.

### Paso 9.2 — Usa variables de entorno

Crea un environment "local" con variables:
- `host_ms_entidad_1 = http://localhost:8081`
- `host_ms_entidad_2 = http://localhost:8082`
- `usuario = admin`
- `password = admin123`

Así cuando cambies puertos no rompes toda la colección.

### Paso 9.3 — Documenta los flujos integrados

Diseña 2-3 flujos completos que prueben la comunicación entre MS:

> Ejemplo:
> 1. POST en `ms-mantencion` con técnico inválido → 422 (validó vía
>    WebClient con `ms-tecnicos`).
> 2. POST en `ms-mantencion` con técnico válido → 201 (y el generador
>    quedó bloqueado vía WebClient con `ms-generadores`).
> 3. GET en `ms-generadores/{id}` → confirma que el estado cambió.

### Paso 9.4 — Exporta la colección

`File → Export → Collection v2.1` y guarda el JSON en una carpeta
`/postman/` del repositorio. Así el docente puede importarla.

### Checklist Fase 9

- [ ] Colección Postman creada con todos los endpoints.
- [ ] Variables de entorno definidas (no URLs hardcodeadas).
- [ ] Al menos 2 flujos integrados documentados.
- [ ] Colección exportada y subida al repositorio.

---

## Fase 10 — Git, colaboración y Trello

### Paso 10.1 — Estructura de commits

**Reglas no negociables:**
- Commits pequeños y temáticos. Un commit = un cambio lógico.
- Mensaje en imperativo y técnico:
  - Bueno: `feat(ms-plantas): agregar validacion @Min en capacidadInstaladaMw`
  - Malo: `cambios`, `arreglos varios`, `subida final`
- **Distribución equitativa:** todos los integrantes deben commitear.
  La rúbrica penaliza si solo uno commitea todo.

### Paso 10.2 — Estrategia de ramas

Recomendación simple para 2-3 personas:
- `main` siempre estable (lo que se entrega).
- Una rama por feature: `feature/ms-mantencion-r5` o `feature/ms-reportes-consumir-3`.
- Pull request a `main` con review del compañero. **Nunca pushear directo a `main`** una vez estabilizado.

### Paso 10.3 — `.gitignore`

Asegúrate que NO suban a Git:
```
target/
*.class
*.jar
.idea/
.vscode/
*.iml
.DS_Store
application-local.properties
```

### Paso 10.4 — Trello / tablero colaborativo

- Crea un tablero con columnas `Backlog`, `En curso`, `En revisión`, `Hecho`.
- Una tarjeta por funcionalidad o por microservicio.
- Cada tarjeta asignada a un integrante.
- Mueve las tarjetas a medida que avanzas.
- Toma una captura del tablero al final para el README (la rúbrica
  evalúa que el tablero exista y tenga avance real).

### Paso 10.5 — Tag y cierre

Cuando termines, **NO modifiques el repo después de la fecha de entrega**.
Para asegurarte:
1. Haz un commit final con mensaje `chore: entrega final EP2`.
2. Crea un tag: `git tag -a v1.0.0 -m "Entrega EP2"` y `git push --tags`.
3. Verifica que la fecha del último commit es anterior al deadline.

### Checklist Fase 10

- [ ] Repositorio público en GitHub con todos los integrantes.
- [ ] Commits distribuidos equitativamente entre los integrantes.
- [ ] Mensajes de commit técnicos y descriptivos (no genéricos).
- [ ] `.gitignore` configurado correctamente.
- [ ] Tablero Trello (o similar) con tareas claras y avance visible.
- [ ] Tag de entrega creado.
- [ ] **No habrá modificaciones después del deadline.**

---

## Fase 11 — README y entrega final

### Paso 11.1 — Estructura mínima del README

Tu `README.md` (en la raíz del repo) debe incluir, mínimo:

1. **Título y descripción** del proyecto y del caso.
2. **Equipo:** nombres completos, RUT y rol de cada integrante.
3. **Stack tecnológico:** versiones de Java, Maven, Spring Boot, etc.
4. **Arquitectura general:** diagrama de los MS y comunicaciones.
5. **Tabla de microservicios:** nombre, puerto, path base, responsabilidad.
6. **Reglas de negocio implementadas:** descripción de cada una y dónde
   está en el código.
7. **Comunicación inter-MS:** tabla de "MS origen → MS destino → endpoint
   consumido → propósito".
8. **Estructura del proyecto:** árbol de carpetas explicado.
9. **Requisitos previos.**
10. **Cómo compilar y ejecutar** (paso a paso, con comandos copiables).
11. **Datos iniciales de prueba.**
12. **Pruebas con Postman:** sección por cada MS con los endpoints más
    importantes y un payload de ejemplo.
13. **Códigos HTTP usados y formato de error.**
14. **Logs estructurados:** ejemplo de salida.
15. **FAQ de defensa técnica:** preguntas que el docente podría hacer y
    las respuestas que les darías. (Esta sección te sirve a ti también.)

### Paso 11.2 — Subir a AVA

- Sube el código fuente al **enlace de AVA grupal** (un solo integrante
  por todo el equipo).
- Cada integrante debe **activar su enlace AVA individual** escribiendo
  su nombre, número de equipo y nombre del proyecto. Si no lo activas,
  pierdes la nota individual.

### Checklist Fase 11

- [ ] README completo con las 15 secciones.
- [ ] Diagrama de arquitectura incluido.
- [ ] Comandos para compilar y ejecutar copiables.
- [ ] Equipo identificado con nombres completos.
- [ ] Subido a AVA grupal.
- [ ] Cada integrante activó su AVA individual.

---

## Fase 12 — Preparar la defensa técnica

> **La defensa pesa el 70% de la nota.** Si construyes un proyecto
> increíble pero no sabes defenderlo, la nota será baja. Dedica al menos
> **3 días completos** a preparar la defensa.

### Paso 12.1 — Conoce todo el código

Aunque te repartiste los MS con tu equipo, **vas a defender cualquier
parte que el profesor decida**. Lee y entiende todos los MS. Anota tus
dudas y resuélvelas con tus compañeros antes de la defensa.

### Paso 12.2 — Practica explicar en voz alta

Por cada microservicio, prepara una explicación de 2 minutos que cubra:
- Qué hace.
- Cuáles son sus entidades principales.
- Qué reglas de negocio implementa.
- Con qué otros MS se comunica y por qué.
- Qué endpoint es el más importante y por qué.

**Grábate explicando.** Vas a notar muletillas, vacíos y partes confusas.

### Paso 12.3 — Practica modificar código en vivo

La rúbrica tiene **25% solo para "modificar código en vivo"** (12% en
validaciones + 13% en logs/excepciones). Practica:

1. **Agregar un campo nuevo a una entidad:**
   - Editar el `model/Entidad.java`.
   - Editar el DTO con la validación.
   - Mapear el campo en el `Service.crear()`.
   - Reiniciar y probar con Postman.
2. **Agregar una validación nueva:**
   - Editar el DTO con `@Min`, `@Pattern`, etc.
   - Reiniciar y forzar el error.
3. **Agregar una excepción nueva:**
   - Crear la clase en `exception/`.
   - Lanzarla desde el Service.
   - Capturarla en el `GlobalExceptionHandler` con su código HTTP.
   - Probar con Postman.
4. **Modificar una llamada WebClient:**
   - Cambiar la URL o el body de un cliente.
   - Reiniciar y probar.

**Cronométrate.** Cada cambio debe estar funcionando en menos de 5 minutos.

### Paso 12.4 — Prepara tus respuestas a preguntas frecuentes

Probables preguntas del docente:
- "¿Por qué este MS está separado de aquel?" → respuesta basada en SRP.
- "¿Qué pasa si X servicio se cae?" → respuesta sobre manejo de errores
  WebClient.
- "Muéstrame dónde está la regla de negocio R3." → debes saber el archivo,
  la línea, y explicarlo.
- "Agrega una validación que diga que el RUT no puede repetirse."
  → unicidad: `@Column(unique=true)` + try/catch o consulta previa.
- "¿Por qué usas `@Service` y no `@Component`?" → semántica del rol.
- "¿Qué diferencia hay entre 400, 404 y 422?" → 400 = validación de
  formato, 404 = recurso inexistente, 422 = regla de negocio.
- "Explícame el flujo desde que llega el POST hasta que se persiste."
  → Controller → DTO valida → Service ejecuta lógica → Repository persiste
  → ResponseEntity 201.

### Paso 12.5 — Prepara tu entorno de defensa

- Tener **todos los MS levantados** desde antes (en terminales separadas
  numeradas o un script `start-all.sh` / `start-all.bat`).
- Postman abierto con la colección y todas las requests listas.
- IDE abierto en pantalla compartida.
- Logs visibles en una terminal.
- Tu README a mano por si el profesor pregunta algo específico.
- Mentalidad calmada. Si no sabes algo, dilo: "déjeme revisar el código
  un momento" es mejor que inventar.

### Checklist Fase 12

- [ ] Conozco TODOS los microservicios, no solo los míos.
- [ ] Practiqué explicar cada MS en voz alta (2 minutos cada uno).
- [ ] Puedo agregar un campo nuevo en menos de 5 minutos.
- [ ] Puedo agregar una validación nueva en menos de 3 minutos.
- [ ] Puedo agregar una excepción nueva con su código HTTP.
- [ ] Puedo modificar una llamada WebClient en vivo.
- [ ] Tengo respuestas preparadas para las preguntas frecuentes.
- [ ] Mi entorno de defensa está listo (script de arranque, Postman, etc.).
- [ ] Sé explicar mi aporte personal al proyecto con commits específicos.

---

## Checklist final de la rúbrica

Esta sección agrupa **TODO lo que la rúbrica oficial evalúa**, organizado
por dimensión y peso. Ve marcando casillas a medida que avanzas.

### Dimensión Entrega de Encargo (30% grupal)

#### Estructura y código

- [ ] **(IE 1.2.1 — 3%)** Patrón CSR aplicado en todos los MS sin mezcla
      de responsabilidades.
- [ ] **(IE 2.1.1 — 2%)** Modelo de BD normalizado, con entidades JPA,
      relaciones correctas y un modelo independiente por MS.
- [ ] **(IE 2.1.2 — 3%)** CRUD completo y funcional en todos los MS,
      retornando JSON válido.
- [ ] **(IE 2.2.1 — 4%)** Reglas de negocio del dominio implementadas
      correctamente en la capa Service.
- [ ] **(IE 2.2.2 — 3%)** Bean Validation aplicada en todos los DTOs,
      con mensajes claros.
- [ ] **(IE 2.2.3 — 2%)** Relaciones entre entidades con integridad
      referencial funcional.
- [ ] **(IE 2.3.1 — 3%)** Manejo de excepciones en todos los endpoints
      con códigos HTTP correctos.
- [ ] **(IE 2.3.2 — 2%)** Logs SLF4J ubicados estratégicamente.
- [ ] **(IE 2.4.1 — 3%)** Comunicación WebClient/Feign funcional entre
      microservicios.
- [ ] **(IE 2.4.2 — 2%)** Endpoints REST que exponen/consumen datos
      remotos respetando convenciones.
- [ ] **(IE 2.5.1 — 2%)** Repositorio GitHub ordenado, commits técnicos
      y distribuidos.
- [ ] **(IE 2.5.2 — 1%)** Tablero Trello (o similar) con tareas claras
      y avance visible.

### Dimensión Defensa (70% individual)

- [ ] **(IE 2.1.3 — 4%)** Puedo justificar el modelado: relaciones,
      normalización, atributos.
- [ ] **(IE 2.1.4 — 6%)** Puedo realizar cambios en vivo (entidad,
      relación, CRUD) y probar con Postman.
- [ ] **(IE 2.2.4 — 6%)** Puedo explicar la lógica de la capa Service
      y el flujo interno.
- [ ] **(IE 2.2.5 — 12%)** Puedo agregar validaciones o reglas en vivo
      y probarlas.
- [ ] **(IE 2.3.3 — 7%)** Puedo interpretar logs y excepciones, identificar
      origen y proponer solución.
- [ ] **(IE 2.3.4 — 13%)** Puedo modificar logs, excepciones y códigos HTTP
      en vivo.
- [ ] **(IE 2.4.3 — 5%)** Puedo explicar el flujo de comunicación remota
      entre MS.
- [ ] **(IE 2.4.4 — 12%)** Puedo modificar llamadas remotas en vivo y
      probarlas.
- [ ] **(IE 2.5.3 — 5%)** Puedo explicar mi aporte personal con commits
      específicos.

### Requisitos administrativos

- [ ] Repositorio GitHub **público** y accesible.
- [ ] Docente y compañeros agregados como colaboradores (si el repo es privado).
- [ ] README.md completo con todas las secciones.
- [ ] Commits con mensajes técnicos (sin "subida final" ni similares).
- [ ] **Cero modificaciones al repositorio después del deadline** (si
      modificas, es 1.0 automático).
- [ ] Subida a AVA grupal hecha (no se puede entregar por otro medio).
- [ ] Cada integrante activó su AVA individual a tiempo.

---

## Errores comunes y cómo evitarlos

### 1. "Mi MS arranca pero los endpoints devuelven 404"

- Verifica que el Controller tenga `@RestController` y `@RequestMapping`.
- Verifica que el paquete del Controller esté **bajo el paquete principal**
  donde está la clase con `@SpringBootApplication`. Spring solo escanea
  ese paquete y sus subpaquetes.

### 2. "WebClient se queda colgado para siempre"

- Configuraste sin timeout. Agrega timeout de conexión y respuesta.
- El MS remoto no está levantado. Verifica con `curl localhost:PORT/actuator/health`.

### 3. "Bean Validation no funciona"

- Falta `spring-boot-starter-validation` en el `pom.xml`.
- Falta `@Valid` antes de `@RequestBody` en el Controller.
- Las anotaciones de validación están en la entidad y no en el DTO.

### 4. "Cambio una entidad y la BD no se actualiza"

- `spring.jpa.hibernate.ddl-auto=update` debería actualizar.
- Si usas H2 en memoria, cada reinicio borra la BD: tus cambios SÍ se
  aplican, pero los datos de prueba se pierden. Usa `@PostConstruct` para
  recargar.

### 5. "El controlador retorna `null` cuando no encuentra"

- ¡Mal! Lanza `ResourceNotFoundException` desde el Service y deja que
  el `GlobalExceptionHandler` retorne 404.

### 6. "Los logs no aparecen"

- Verifica el nivel: `logging.level.cl.duoc=DEBUG` en
  `application.properties`.
- ¿Estás usando `System.out.println`? **No.** Usa SLF4J.

### 7. "Conflicto de puertos al levantar varios MS"

- Cada `application.properties` debe tener un `server.port` distinto.
- Si Windows reporta "puerto en uso": `netstat -ano | findstr :8081`,
  toma el PID y `taskkill /PID <pid> /F`.

### 8. "Mi compañero hizo todo y yo no sé nada"

- **Detén todo y reorganicen.** La defensa es individual y vas a sacar
  1.0 si no sabes el código. Pídele a tu equipo una reunión donde te
  expliquen los MS que no hiciste, lee y modifica el código tú mismo.

---

## Recursos recomendados

### Documentación oficial

- Spring Boot: https://docs.spring.io/spring-boot/index.html
- Spring Web (REST): https://docs.spring.io/spring-framework/reference/web/webmvc.html
- Spring Data JPA: https://docs.spring.io/spring-data/jpa/reference/index.html
- Bean Validation: https://beanvalidation.org/2.0/spec/
- WebClient: https://docs.spring.io/spring-framework/reference/web/webflux-webclient.html

### Convenciones REST

- Restful API design: https://restfulapi.net/
- Códigos HTTP: https://developer.mozilla.org/en-US/docs/Web/HTTP/Status

### Herramientas

- Postman: https://www.postman.com/downloads/
- Trello: https://trello.com/
- DBeaver (cliente SQL): https://dbeaver.io/
- draw.io para diagramas: https://app.diagrams.net/

---

## Mensaje final

Construir 10+ microservicios desde cero es un desafío grande, pero **es
absolutamente alcanzable** si trabajas ordenado, con tu equipo y empiezas
temprano. La diferencia entre un equipo que saca 7.0 y uno que saca 4.0
**no es talento, es disciplina:**

- Empezar el día 1, no la semana 9.
- Construir un MS completo antes de empezar el siguiente.
- Hacer commits pequeños y frecuentes.
- Probar cada cambio con Postman antes de pasar al siguiente.
- Practicar la defensa en voz alta varios días antes.

Cuando te bloquees, **lee el error completo**, vuelve a esta guía,
pregúntale al equipo y al docente. **No copies código que no entiendes.**
Cada línea que escribas debes poder explicarla en la defensa.

Confía en el proceso. Construir software distribuido es exactamente lo que
hacen las empresas reales. Lo que aprendes aquí te va a servir el resto
de tu carrera.

**Mucho éxito. A construir.**
