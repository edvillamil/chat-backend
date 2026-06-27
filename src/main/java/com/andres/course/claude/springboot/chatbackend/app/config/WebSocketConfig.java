package com.andres.course.claude.springboot.chatbackend.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// Configuracion STOMP sobre WebSocket.
//   - El cliente abre la conexion en /ws.
//   - Envia mensajes a /app/** (los enruta @MessageMapping en los controladores).
//   - Se suscribe a /topic/** para recibir el broadcast del broker.
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Broker en memoria:
        //  - /topic : broadcast a todos (mensajes, lista de usuarios).
        //  - /queue : destinos por usuario (@SendToUser, p.ej. resultado del join).
        registry.enableSimpleBroker("/topic", "/queue");
        // Prefijo de los destinos manejados por @MessageMapping.
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint del handshake. En desarrollo se permite cualquier puerto de
        // localhost (Vite puede usar 5173 u otro). Restringir en produccion.
        // (Cliente nativo @stomp/stompjs; si se usa SockJS, anadir .withSockJS()).
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("http://localhost:*");
    }
}
