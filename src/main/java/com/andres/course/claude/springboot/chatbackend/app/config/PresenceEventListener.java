package com.andres.course.claude.springboot.chatbackend.app.config;

import com.andres.course.claude.springboot.chatbackend.app.services.MessageService;
import com.andres.course.claude.springboot.chatbackend.app.services.PresenceService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

// Al cerrarse una sesion WebSocket (logout explicito, cierre de pestana o caida
// de red) se quita al usuario del roster, se difunde la lista actualizada y un
// aviso "X ha salido del chat" a /topic/sala para el resto de conectados.
@Component
public class PresenceEventListener {

    private final PresenceService presence;
    private final MessageService messages;
    private final SimpMessagingTemplate messaging;

    public PresenceEventListener(PresenceService presence, MessageService messages,
            SimpMessagingTemplate messaging) {
        this.presence = presence;
        this.messages = messages;
        this.messaging = messaging;
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        String removed = presence.remove(event.getSessionId());
        if (removed != null) {
            messaging.convertAndSend("/topic/usuarios", presence.connectedUsers());
            messaging.convertAndSend("/topic/sala",
                    messages.systemNotification(removed + " ha salido del chat"));
        }
    }
}
