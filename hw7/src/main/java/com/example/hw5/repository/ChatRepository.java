package com.example.hw5.repository;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.domain.Contact;
import com.example.hw5.entity.ChatEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<ChatEntity, Long> {

    @Query("""
            select new com.example.hw5.domain.ChatDetails(c.id, c.title, c.description, o.id, o.name, count(distinct p.id))
            from ChatEntity c
            join c.owner o
            left join c.participants p
            where c.id = :chatId
            group by c.id, c.title, c.description, o.id, o.name
            """)
    Optional<ChatDetails> findDetailsById(@Param("chatId") Long chatId);

    @Query("""
            select new com.example.hw5.domain.ChatDetails(c.id, c.title, c.description, o.id, o.name, count(distinct p.id))
            from ChatEntity c
            join c.owner o
            left join c.participants p
            group by c.id, c.title, c.description, o.id, o.name
            order by c.id
            """)
    List<ChatDetails> findAllDetails();

    long countByOwner_Id(Long ownerId);

    @EntityGraph(attributePaths = "participants")
    @Query("select c from ChatEntity c where c.id = :chatId")
    Optional<ChatEntity> findByIdWithParticipants(@Param("chatId") Long chatId);

    @Query("""
            select count(p)
            from ChatEntity c
            join c.participants p
            where c.id = :chatId and p.id = :contactId
            """)
    long countParticipantInChat(@Param("chatId") Long chatId, @Param("contactId") Long contactId);

    @Query("""
            select new com.example.hw5.domain.Contact(p.id, p.name, p.email, p.phone)
            from ChatEntity c
            join c.participants p
            where c.id = :chatId
            order by p.id
            """)
    List<Contact> findParticipantContacts(@Param("chatId") Long chatId);
}
