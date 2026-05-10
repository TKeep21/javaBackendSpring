package com.example.hw5.repository;

import com.example.hw5.domain.ChatMessage;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository {

    ChatMessage create(ChatMessage message);

    Optional<ChatMessage> findById(Long id);

    List<ChatMessage> findByChatId(Long chatId);

    ChatMessage update(ChatMessage message);

    void deleteById(Long id);

    boolean existsById(Long id);

    long countByAuthorId(Long authorId);
}
