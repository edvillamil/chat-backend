package com.andres.course.claude.springboot.chatbackend.app.controllers;

import com.andres.course.claude.springboot.chatbackend.app.dto.JoinRequest;
import com.andres.course.claude.springboot.chatbackend.app.dto.JoinResult;
import com.andres.course.claude.springboot.chatbackend.app.services.MessageService;
import com.andres.course.claude.springboot.chatbackend.app.services.PresenceService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

// Presencia: registro del usuario al conectarse y difusion de la lista.
@Controller
public class PresenceController {

    private final PresenceService presence;
    private final MessageService messages;
    private final SimpMessagingTemplate messaging;

    public PresenceController(PresenceService presence, MessageService messages,
            SimpMessagingTemplate messaging) {
        this.presence = presence;
        this.messages = messages;
        this.messaging = messaging;
    }

    // Cliente envia a /app/join {username}.
    // - El resultado (aceptado / nombre en uso) vuelve SOLO a ese cliente
    //   via /user/queue/join-result (@SendToUser).
    // - Si se acepta, se difunde la lista actualizada a /topic/usuarios y un
    //   aviso "X se ha conectado al chat" a /topic/sala para todos los conectados.
    @MessageMapping("/join")
    @SendToUser("/queue/join-result")
    public JoinResult join(@Valid @Payload JoinRequest request, SimpMessageHeaderAccessor accessor) {
        String sessionId = accessor.getSessionId();
        String username = request.username().trim();

        boolean accepted = presence.join(sessionId, username);
        if (!accepted) {
            return new JoinResult(false, username, "El nombre ya esta en uso");
        }
        messaging.convertAndSend("/topic/usuarios", presence.connectedUsers());
        messaging.convertAndSend("/topic/sala",
                messages.systemNotification(username + " se ha conectado al chat"));
        return new JoinResult(true, username, null);
    }
}
