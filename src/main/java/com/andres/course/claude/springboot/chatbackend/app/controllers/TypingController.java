package com.andres.course.claude.springboot.chatbackend.app.controllers;

import com.andres.course.claude.springboot.chatbackend.app.dto.TypingDto;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

// Indicador de "esta escribiendo": relay puro. No hay estado ni persistencia,
// asi que no delega en un service; solo reenvia la senal a los suscriptores.
//   Cliente -> SEND /app/typing {username, typing}
//           -> broadcast /topic/escribiendo (el front ignora su propia senal).
@Controller
public class TypingController {

    @MessageMapping("/typing")
    @SendTo("/topic/escribiendo")
    public TypingDto typing(@Valid @Payload TypingDto event) {
        return event;
    }
}
