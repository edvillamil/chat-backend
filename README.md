# Chat Backend (Spring Boot)

Backend del chat en tiempo real. Acompaña al frontend React **`../1-chat-react`** y le da
servicio por **WebSocket/STOMP** (mensajes y presencia) más una API REST para el historial.

## 🛠️ Stack

- **Java 21** (LTS) · **Spring Boot 4.1** · **Maven** (con Maven Wrapper) · packaging `jar`.
- Spring Web (MVC) · WebSocket/STOMP · Spring Data JPA · Bean Validation · Actuator.
- **PostgreSQL** (Supabase) para persistencia. H2 solo para los tests.
- Paquete base: `com.andres.course.claude.springboot.chatbackend.app`.

## 🚀 Cómo ejecutarlo

Arranca en `http://localhost:8080`. Necesita un **JDK 21** (libera el 8080 si está ocupado).

```powershell
# Windows (PowerShell)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
.\mvnw.cmd -DskipTests spring-boot:run
```

```bash
# macOS / Linux
./mvnw -DskipTests spring-boot:run
```

Otros comandos útiles:

```powershell
.\mvnw.cmd -DskipTests clean compile   # compilar (gate de verificación)
.\mvnw.cmd test                        # ejecutar tests
```

> Para usar otro puerto: `... spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"`.

## 🌐 Endpoints

### REST

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/messages` | Historial reciente (últimos 50, orden cronológico) |
| `GET` | `/api/users` | Snapshot de usuarios conectados |
| `GET` | `/actuator/health` | Estado de la app |

### WebSocket / STOMP

Handshake en **`/ws`** (en desarrollo se permite cualquier origen `http://localhost:*`).
Broker en memoria sobre `/topic` (broadcast) y `/queue` (respuestas por usuario).

| Tipo | Destino | Descripción |
|------|---------|-------------|
| `SEND` | `/app/join` | Registrar usuario `{username}` — **nombres únicos** (case-insensitive) |
| `SUB`  | `/user/queue/join-result` | Resultado del registro, solo para ese cliente `{accepted, username, reason}` |
| `SEND` | `/app/chat` | Enviar mensaje `{username, text}` (se persiste y reenvía) |
| `SUB`  | `/topic/sala` | Mensajes en tiempo real (`{id, username, text, time}`) |
| `SUB`  | `/topic/usuarios` | Lista de conectados en tiempo real (`string[]`) |

La presencia es **efímera** (en memoria): al cerrarse la sesión WebSocket —logout, cierre
de pestaña o caída de red— el usuario se quita automáticamente y se difunde la lista.

## 🗄️ Persistencia: PostgreSQL (Supabase)

Los mensajes se guardan en **PostgreSQL en Supabase** (`ddl-auto=update`, persisten entre
reinicios). La conexión **no se versiona**: `application.properties` la toma de variables de
entorno o de `src/main/resources/application-local.properties` (ignorado por git):

```ini
SUPABASE_DB_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require
SUPABASE_DB_USER=postgres
SUPABASE_DB_PASSWORD=...
```

> ⚠️ **Usa el Session pooler, no la conexión directa.** `db.<ref>.supabase.co` es solo
> IPv6 y falla en redes sin IPv6. En el dashboard (**Connect → Session pooler**) copia el
> host `aws-1-<region>.pooler.supabase.com:5432`; con el pooler el usuario es
> `postgres.<project-ref>`. Para Spring/Hibernate usa el **session pooler (5432)**, no el
> de transacción (6543).

Los **tests** usan H2 en memoria (`src/test/resources/application.properties`), así que
`mvnw.cmd test` no requiere Supabase.

## 📁 Estructura

```
src/main/java/.../chatbackend/app/
├── Application.java          # @SpringBootApplication (entry point)
├── models/                   # @Entity JPA (Message)
├── repositories/             # interfaces JpaRepository (MessageRepository)
├── services/                 # lógica (MessageService, PresenceService)
├── controllers/              # ChatController / PresenceController (STOMP),
│                             # MessageController / UserController (REST)
├── dto/                      # records (MessageDto, JoinRequest, JoinResult)
├── mapper/                   # mappers explícitos entity <-> dto (MessageMapper)
└── config/                   # WebSocketConfig, CorsConfig, PresenceEventListener
```

Arquitectura por capas: controladores delgados → delegan en services y devuelven DTOs
(nunca entidades). Los DTOs son `record` inmutables y la conversión va por mappers
explícitos.
