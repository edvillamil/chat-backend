package com.andres.course.claude.springboot.chatbackend.app.repositories;

import com.andres.course.claude.springboot.chatbackend.app.models.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

    // Historial reciente en orden cronologico (los 50 mas antiguos primero).
    List<Message> findTop50ByOrderByCreatedAtAsc();
}
