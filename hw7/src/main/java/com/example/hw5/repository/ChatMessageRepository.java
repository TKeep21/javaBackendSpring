package com.example.hw5.repository;

import com.example.hw5.entity.ChatMessageEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, Long> {

    @EntityGraph(attributePaths = {"chat", "author"})
    @Query("select m from ChatMessageEntity m where m.id = :id")
    Optional<ChatMessageEntity> findByIdWithChatAndAuthor(@Param("id") Long id);

    @EntityGraph(attributePaths = {"author"})
    @Query("""
            select m
            from ChatMessageEntity m
            where m.chat.id = :chatId
            order by m.createdAt, m.id
            """)
    List<ChatMessageEntity> findAllByChatIdOrderByCreatedAt(@Param("chatId") Long chatId);

    long countByAuthor_Id(Long authorId);
}
