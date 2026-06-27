# Chat Backend (Spring Boot)

Backend del chat en tiempo real. Acompaña al frontend React **`../1-chat-react`** y le da
servicio por **WebSocket/STOMP** (mensajes y presencia) más una API REST para el historial.

## 🛠️ Stack

- **Java 21** (LTS) · **Spring Boot 4.1** · **Maven** (con Maven Wrapper) · packaging `jar`.
- Spring Web (MVC) · WebSocket/STOMP · Spring Data JPA · Bean Validation · Actuator.
- **H2 en memoria** (desarrollo). Driver **PostgreSQL** incluido para migrar a Supabase.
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

## 🗄️ Persistencia: H2 → Supabase

Por defecto **H2 en memoria** (cero configuración; los datos se pierden al reiniciar).
Consola: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:chat`, usuario `sa`, sin
contraseña).

Para migrar a **Supabase (PostgreSQL)**: en `src/main/resources/application.properties`
descomenta el bloque de Supabase, quita el de H2 y define por entorno:

```ini
SUPABASE_DB_URL=jdbc:postgresql://<host>:5432/postgres
SUPABASE_DB_USER=...
SUPABASE_DB_PASSWORD=...
```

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
