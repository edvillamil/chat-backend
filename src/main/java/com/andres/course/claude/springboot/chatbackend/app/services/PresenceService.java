package com.andres.course.claude.springboot.chatbackend.app.services;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

// Presencia en memoria (NO se persiste): estado efimero de las sesiones WebSocket.
// Mapea id de sesion STOMP -> username para poder limpiar al desconectar.
@Service
public class PresenceService {

    private final Map<String, String> sessionToUser = new ConcurrentHashMap<>();

    // Intenta registrar al usuario. Devuelve false si el nombre ya esta en uso
    // por OTRA sesion (comparacion sin distinguir mayusculas). synchronized para
    // que la comprobacion + alta sean atomicas y el nombre sea realmente unico.
    public synchronized boolean join(String sessionId, String username) {
        boolean taken = sessionToUser.entrySet().stream()
                .anyMatch(e -> e.getValue().equalsIgnoreCase(username)
                        && !e.getKey().equals(sessionId));
        if (taken) {
            return false;
        }
        sessionToUser.put(sessionId, username);
        return true;
    }

    // Quita la sesion al desconectar y devuelve el username que tenia (o null).
    public synchronized String remove(String sessionId) {
        return sessionToUser.remove(sessionId);
    }

    // Lista de conectados, ordenada, para broadcast o snapshot REST.
    public List<String> connectedUsers() {
        return sessionToUser.values().stream().distinct().sorted().toList();
    }
}
