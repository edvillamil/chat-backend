package com.andres.course.claude.springboot.chatbackend.app.mapper;

import com.andres.course.claude.springboot.chatbackend.app.dto.MessageDto;
import com.andres.course.claude.springboot.chatbackend.app.models.Message;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

// Conversion explicita entity <-> dto (sin reflexion).
@Component
public class MessageMapper {

    private static final String SYSTEM_AUTHOR = "Sistema";

    private static final DateTimeFormatter HHMM =
            DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());

    // Secuencia de ids para avisos del sistema: negativa y decreciente para no
    // colisionar nunca con los ids (positivos) que asigna la BD.
    private final AtomicLong systemSeq = new AtomicLong(-1L);

    // entity -> dto: createdAt se formatea como hora "HH:mm" para el frontend.
    public MessageDto toDto(Message entity) {
        String time = entity.getCreatedAt() == null ? null : HHMM.format(entity.getCreatedAt());
        return new MessageDto(entity.getId(), entity.getUsername(), entity.getText(), time, "chat");
    }

    // Aviso efimero del sistema (presencia). NO se persiste: lleva un id negativo
    // unico y type="system" para que el frontend lo deduplique y lo pinte aparte.
    public MessageDto systemNotification(String text) {
        return new MessageDto(systemSeq.getAndDecrement(), SYSTEM_AUTHOR, text,
                HHMM.format(Instant.now()), "system");
    }

    // dto -> entity: id y createdAt los gestiona JPA / @PrePersist, no el cliente.
    public Message toEntity(MessageDto dto) {
        Message entity = new Message();
        entity.setUsername(dto.username());
        entity.setText(dto.text());
        return entity;
    }
}
