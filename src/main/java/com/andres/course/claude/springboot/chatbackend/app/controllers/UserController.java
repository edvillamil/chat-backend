package com.andres.course.claude.springboot.chatbackend.app.controllers;

import com.andres.course.claude.springboot.chatbackend.app.services.PresenceService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// REST: snapshot de usuarios conectados (la lista en tiempo real va por
// /topic/usuarios; este endpoint sirve para consultar el estado actual).
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final PresenceService presence;

    public UserController(PresenceService presence) {
        this.presence = presence;
    }

    @GetMapping
    public List<String> connected() {
        return presence.connectedUsers();
    }
}
