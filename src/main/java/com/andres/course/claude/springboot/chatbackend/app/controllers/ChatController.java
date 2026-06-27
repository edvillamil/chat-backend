package com.andres.course.claude.springboot.chatbackend.app.controllers;

import com.andres.course.claude.springboot.chatbackend.app.dto.MessageDto;
import com.andres.course.claude.springboot.chatbackend.app.services.MessageService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

// Controlador STOMP del chat (delgado): recibe, delega en el service y reenvia.
@Controller
public class ChatController {

    private final MessageService service;

    public ChatController(MessageService service) {
        this.service = service;
    }

    // Cliente envia a /app/chat -> se persiste -> broadcast a /topic/sala.
    @MessageMapping("/chat")
    @SendTo("/topic/sala")
    public MessageDto handle(@Valid @Payload MessageDto incoming) {
        return service.save(incoming);
    }
}
