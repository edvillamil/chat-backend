# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Guía para Claude Code al trabajar en este repositorio (backend del chat).

## Qué es esto

Backend del proyecto de chat. Acompaña al frontend `1-chat-react` (Vite + React +
Tailwind, carpeta hermana `../1-chat-react`). El dominio del chat ya está implementado:
mensajes persistidos (`Message`) y presencia de usuarios conectados en memoria. El chat
funciona end-to-end vía STOMP sobre WebSocket; el frontend conecta contra este backend.

## Stack

- **Java 21** (LTS; el skill propone 25, pero en este equipo el JDK instalado es Temurin
  21 — subir a 25 cuando haya un JDK 25), **Spring Boot 4.1.0**, **Maven** (con Maven
  Wrapper), packaging `jar`.
- Config en `application.properties` (no YAML).
- groupId `com.andres.course.claude.springboot`, artifactId `2-chat-backend`.
- Paquete base: `com.andres.course.claude.springboot.chatbackend.app`.
- Dependencias: web (MVC), validation, data-jpa, **websocket**, actuator, devtools,
  **h2** (BD actual) y **postgresql** (driver listo para migrar a Supabase).

## Comandos

- `mvnw.cmd -DskipTests spring-boot:run` — levantar la app (http://localhost:8080).
- `mvnw.cmd -DskipTests clean compile` — compilar (gate de verificación).
- `mvnw.cmd test` — ejecutar tests.

> Windows: usar `mvnw.cmd`. La app **arranca sin configuración extra** usando H2 en
> memoria. Consola H2 en http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:chat`,
> usuario `sa`, sin contraseña).

## Arquitectura (capas)

```
.../chatbackend/app/
├── Application.java     # @SpringBootApplication (entry point)
├── models/              # @Entity JPA
├── repositories/        # interfaces JpaRepository
├── services/            # lógica de negocio + conversión vía mapper
├── controllers/         # @RestController y @MessageMapping (STOMP)
├── dto/                 # records (request = response), sin campos sensibles/auditoría
├── mapper/              # mappers explícitos entity <-> dto
└── config/              # WebSocketConfig (STOMP), CORS, etc.
```

Controladores delgados → delegan en services y devuelven DTOs (nunca entidades). La
lógica de negocio vive en services. Los DTOs son `record` inmutables.

## Transporte: WebSocket / STOMP

Chat en tiempo real vía STOMP sobre WebSocket (`config/WebSocketConfig`). Handshake en
**`/ws`** (en desarrollo se permite cualquier puerto de localhost: `http://localhost:*`;
restringir en producción). Broker en memoria sobre `/topic` (broadcast) y `/queue`
(respuestas por usuario). REST con CORS para `/api/**` (`config/CorsConfig`, mismos
orígenes, métodos GET/POST).

**Mensajes** (persistidos en BD):
- `SEND /app/chat {username, text}` → `ChatController` persiste y reenvía.
- `SUBSCRIBE /topic/sala` → mensajes en tiempo real (`MessageDto` con `id` y `time`).
- `GET /api/messages` → historial inicial (REST, `MessageController`).

**Presencia / usuarios conectados** (en memoria, NO persistida — `PresenceService`):
- `SEND /app/join {username}` → registra al usuario. **Nombres únicos** (case-insensitive).
- `SUBSCRIBE /user/queue/join-result` → resultado del join SOLO para ese cliente
  (`{accepted, username, reason}`; `accepted=false` si el nombre está en uso).
- `SUBSCRIBE /topic/usuarios` → lista de conectados en tiempo real (`string[]`).
- `GET /api/users` → snapshot de conectados (REST, `UserController`).
- `PresenceEventListener` escucha `SessionDisconnectEvent` → al cerrarse el WS (logout,
  cierre de pestaña o caída de red) quita al usuario y difunde la lista.

> Flujo de conexión del frontend: abrir `/ws`, suscribirse a `join-result`, `/topic/sala`
> y `/topic/usuarios`, hacer `SEND /app/join`; si `accepted` → conectado, precargar con
> `GET /api/messages`. Verificado end-to-end con un smoke test STOMP (7/7).

El frontend reemplazará los stubs `// Pendiente:` de
`../1-chat-react/src/hooks/useChatSession.js` con un cliente STOMP.

## Persistencia: H2 (ahora) → Supabase (después)

Actualmente **H2 en memoria** (cero config; ver `application.properties`). Los datos se
pierden al reiniciar. Para migrar a Supabase (PostgreSQL): descomentar el bloque Supabase
en `application.properties`, quitar el bloque H2 y definir por entorno:

```
SUPABASE_DB_URL=jdbc:postgresql://<host>:5432/postgres
SUPABASE_DB_USER=...
SUPABASE_DB_PASSWORD=...
```

## Skill

Para crear/modificar entidades, repositorios, services o controladores usar el skill
**`spring-boot-best-practices`** (instalado en `../1-chat-react/.claude/skills/`), que
fija estas convenciones (capas, DTO records, mappers explícitos).
