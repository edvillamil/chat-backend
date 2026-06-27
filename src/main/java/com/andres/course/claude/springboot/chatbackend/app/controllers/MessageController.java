package com.andres.course.claude.springboot.chatbackend.app.controllers;

import com.andres.course.claude.springboot.chatbackend.app.dto.MessageDto;
import com.andres.course.claude.springboot.chatbackend.app.services.MessageService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// REST: historial de mensajes para precargar el chat al conectar
// (reemplaza el mock sampleMessages del frontend).
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    @GetMapping
    public List<MessageDto> history() {
        return service.recentHistory();
    }
}
