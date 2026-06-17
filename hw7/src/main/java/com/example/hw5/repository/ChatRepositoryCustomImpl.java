package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

@Repository
public class ChatRepositoryCustomImpl implements ChatRepositoryCustom {

    private final DatabaseClient databaseClient;

    public ChatRepositoryCustomImpl(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Long> countParticipantInChat(Long chatId, Long contactId) {
        return databaseClient.sql("""
                        select count(*) as cnt
                        from chat_participants
                        where chat_id = :chatId and contact_id = :contactId
                        """)
                .bind("chatId", chatId)
                .bind("contactId", contactId)
                .map((row, metadata) -> row.get("cnt", Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    @Override
    public Flux<Contact> findParticipantContacts(Long chatId) {
        return databaseClient.sql("""
                        select c.id, c.name, c.email, c.phone, c.user_id, u.username
                        from chat_participants cp
                        join contacts c on c.id = cp.contact_id
                        join users u on u.id = c.user_id
                        where cp.chat_id = :chatId
                        order by c.id
                        """)
                .bind("chatId", chatId)
                .map((row, metadata) -> new Contact(
                        row.get("id", Long.class),
                        row.get("name", String.class),
                        row.get("email", String.class),
                        row.get("phone", String.class),
                        row.get("user_id", Long.class),
                        row.get("username", String.class),
                        Set.of()
                ))
                .all();
    }

    @Override
    public Mono<Void> addParticipant(Long chatId, Long contactId) {
        return databaseClient.sql("""
                        insert into chat_participants(chat_id, contact_id)
                        values (:chatId, :contactId)
                        """)
                .bind("chatId", chatId)
                .bind("contactId", contactId)
                .fetch()
                .rowsUpdated()
                .then();
    }

    @Override
    public Mono<Long> removeParticipant(Long chatId, Long contactId) {
        return databaseClient.sql("""
                        delete from chat_participants
                        where chat_id = :chatId and contact_id = :contactId
                        """)
                .bind("chatId", chatId)
                .bind("contactId", contactId)
                .fetch()
                .rowsUpdated();
    }

    @Override
    public Mono<Void> removeParticipantsByChatId(Long chatId) {
        return databaseClient.sql("""
                        delete from chat_participants
                        where chat_id = :chatId
                        """)
                .bind("chatId", chatId)
                .fetch()
                .rowsUpdated()
                .then();
    }
}
