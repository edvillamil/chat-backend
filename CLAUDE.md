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
  **postgresql** (BD de la app, runtime) y **h2** (solo `test`).

## Comandos

- `mvnw.cmd -DskipTests spring-boot:run` — levantar la app (http://localhost:8080).
- `mvnw.cmd -DskipTests clean compile` — compilar (gate de verificación).
- `mvnw.cmd test` — ejecutar tests.

> Windows: usar `mvnw.cmd`. La app necesita las credenciales de la BD (Supabase): se leen
> de `src/main/resources/application-local.properties` (ignorado por git) o de variables de
> entorno `SUPABASE_DB_URL` / `SUPABASE_DB_USER` / `SUPABASE_DB_PASSWORD`. Sin ellas la app
> no arranca (fail-fast). Los **tests** usan H2 en memoria (`src/test/resources/application.properties`),
> así que `mvnw.cmd test` no necesita Supabase.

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

## Persistencia: PostgreSQL (Supabase)

Los mensajes (`Message`) se persisten en **PostgreSQL en Supabase** (`ddl-auto=update`).
`application.properties` toma la conexión de variables de entorno / un archivo local
**ignorado por git**:

```
SUPABASE_DB_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require
SUPABASE_DB_USER=postgres        # o postgres.<project-ref> si se usa el pooler
SUPABASE_DB_PASSWORD=...
```

> **Conexión directa vs pooler.** La conexión directa `db.<ref>.supabase.co:5432` es
> **solo IPv6**; en redes sin IPv6 falla con `UnknownHostException`. Usar entonces el
> **Session pooler** (IPv4): host `aws-1-<region>.pooler.supabase.com:5432` y usuario
> `postgres.<project-ref>` (el host exacto está en el dashboard → Connect → Session pooler).
> Para Spring + Hibernate, **session pooler (5432)**, no el transaction pooler (6543).

Para desarrollo local hay un `src/main/resources/application-local.properties`
(gitignored) con la URL del pooler y la contraseña; `application.properties` lo carga con
`spring.config.import=optional:...`. Los **tests** usan H2 (`src/test/resources/`).

## Skill

Para crear/modificar entidades, repositorios, services o controladores usar el skill
**`spring-boot-best-practices`** (instalado en `../1-chat-react/.claude/skills/`), que
fija estas convenciones (capas, DTO records, mappers explícitos).
