package com.andres.course.claude.springboot.chatbackend.app.dto;

import jakarta.validation.constraints.NotBlank;

// Payload que el cliente envia a /app/join para anunciar su presencia.
public record JoinRequest(@NotBlank String username) {
}
