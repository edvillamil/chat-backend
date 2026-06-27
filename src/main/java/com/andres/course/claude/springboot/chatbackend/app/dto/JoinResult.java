package com.andres.course.claude.springboot.chatbackend.app.dto;

// Respuesta del join enviada SOLO al cliente que se conecta (@SendToUser).
// accepted=false cuando el nombre ya esta en uso; reason explica el motivo.
public record JoinResult(boolean accepted, String username, String reason) {
}
