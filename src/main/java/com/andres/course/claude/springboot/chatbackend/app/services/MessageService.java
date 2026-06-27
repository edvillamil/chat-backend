package com.andres.course.claude.springboot.chatbackend.app.services;

import com.andres.course.claude.springboot.chatbackend.app.dto.MessageDto;
import com.andres.course.claude.springboot.chatbackend.app.mapper.MessageMapper;
import com.andres.course.claude.springboot.chatbackend.app.models.Message;
import com.andres.course.claude.springboot.chatbackend.app.repositories.MessageRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final MessageRepository repository;
    private final MessageMapper mapper;

    public MessageService(MessageRepository repository, MessageMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // Persiste un mensaje entrante y devuelve el DTO ya con id y hora.
    @Transactional
    public MessageDto save(MessageDto request) {
        Message saved = repository.save(mapper.toEntity(request));
        return mapper.toDto(saved);
    }

    // Historial reciente para precargar el chat al conectar.
    @Transactional(readOnly = true)
    public List<MessageDto> recentHistory() {
        return repository.findTop50ByOrderByCreatedAtAsc().stream()
                .map(mapper::toDto)
                .toList();
    }

    // Aviso efimero del sistema (p. ej. "X se ha conectado al chat"). NO se
    // persiste: la presencia es efimera, igual que el roster de conectados.
    public MessageDto systemNotification(String text) {
        return mapper.systemNotification(text);
    }
}
