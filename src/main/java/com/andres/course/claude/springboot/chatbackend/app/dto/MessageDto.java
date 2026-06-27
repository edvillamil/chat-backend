package com.andres.course.claude.springboot.chatbackend.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO unico para request y response.
// - En entrada (cliente -> servidor) solo importan username y text; id, time y type van nulos.
// - En salida (servidor -> clientes) el mapper rellena id, time ("HH:mm") y type.
//   type = "chat" para mensajes normales, "system" para avisos de presencia
//   (p. ej. "X se ha conectado") que el frontend pinta de forma distinta.
public record MessageDto(
        Long id,
        @NotBlank String username,
        @NotBlank @Size(max = 1000) String text,
        String time,
        String type
) {
}
