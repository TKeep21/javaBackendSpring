package com.example.hw5.repository;

import com.example.hw5.domain.Chat;
import com.example.hw5.domain.ChatDetails;

import java.util.List;
import java.util.Optional;

public interface ChatRepository {

    Chat create(Chat chat);

    Optional<Chat> findById(Long id);

    Optional<ChatDetails> findDetailedById(Long id);

    List<ChatDetails> findAllDetailed();

    Chat update(Chat chat);

    void deleteById(Long id);

    boolean existsById(Long id);

    long countByOwnerId(Long ownerId);
}
