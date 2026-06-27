package com.andres.course.claude.springboot.chatbackend.app.dto;

import jakarta.validation.constraints.NotBlank;

// Senal efimera de "esta escribiendo": el cliente la envia a /app/typing y el
// servidor la reenvia a /topic/escribiendo. NO se persiste.
//   typing=true  -> el usuario esta escribiendo
//   typing=false -> dejo de escribir (envio el mensaje o paro)
public record TypingDto(@NotBlank String username, boolean typing) {
}
