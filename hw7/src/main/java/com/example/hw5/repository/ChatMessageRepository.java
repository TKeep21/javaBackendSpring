package com.example.hw5.repository;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.entity.ChatMessageEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChatMessageRepository extends ReactiveCrudRepository<ChatMessageEntity, Long> {

    @Query("""
            select m.id,
                   m.chat_id,
                   m.author_id,
                   a.name as author_name,
                   m.content,
                   m.created_at
            from chat_messages m
            join contacts a on a.id = m.author_id
            where m.id = :id
            """)
    Mono<ChatMessage> findDomainById(@Param("id") Long id);

    @Query("""
            select m.id,
                   m.chat_id,
                   m.author_id,
                   a.name as author_name,
                   m.content,
                   m.created_at
            from chat_messages m
            join contacts a on a.id = m.author_id
            where m.chat_id = :chatId
            order by m.created_at, m.id
            """)
    Flux<ChatMessage> findAllByChatIdOrderByCreatedAt(@Param("chatId") Long chatId);

    Mono<Long> countByAuthorId(Long authorId);
}
