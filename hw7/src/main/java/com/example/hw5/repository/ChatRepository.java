package com.example.hw5.repository;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.entity.ChatEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChatRepository extends ReactiveCrudRepository<ChatEntity, Long>, ChatRepositoryCustom {

    @Query("""
            select c.id,
                   c.title,
                   c.description,
                   o.id as owner_id,
                   o.name as owner_name,
                   count(cp.contact_id) as participants_count
            from chats c
            join contacts o on o.id = c.owner_id
            left join chat_participants cp on cp.chat_id = c.id
            where c.id = :chatId
            group by c.id, c.title, c.description, o.id, o.name
            """)
    Mono<ChatDetails> findDetailsById(@Param("chatId") Long chatId);

    @Query("""
            select c.id,
                   c.title,
                   c.description,
                   o.id as owner_id,
                   o.name as owner_name,
                   count(cp.contact_id) as participants_count
            from chats c
            join contacts o on o.id = c.owner_id
            left join chat_participants cp on cp.chat_id = c.id
            group by c.id, c.title, c.description, o.id, o.name
            order by c.id
            """)
    Flux<ChatDetails> findAllDetails();

    Mono<Long> countByOwnerId(Long ownerId);
}
