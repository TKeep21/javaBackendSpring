package com.example.hw5.repository;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.domain.Contact;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ContactEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
class JpaChatRepositoryTest {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void findAllDetailsReturnsOwnerAndParticipantsCount() {
        List<ChatDetails> chats = chatRepository.findAllDetails();

        assertThat(chats).isNotEmpty();
        assertThat(chats).anyMatch(chat -> chat.id() == 1L && chat.ownerName().equals("Alice") && chat.participantsCount() == 2);
    }

    @Test
    void participantQueriesWork() {
        List<Contact> participants = chatRepository.findParticipantContacts(1L);

        assertThat(participants).hasSize(2);
        assertThat(chatRepository.countParticipantInChat(1L, 2L)).isEqualTo(1);
    }

    @Test
    void findByIdWithParticipantsLoadsCollectionForUpdateScenario() {
        ChatEntity chat = chatRepository.findByIdWithParticipants(1L).orElseThrow();
        ContactEntity contact = testEntityManager.find(ContactEntity.class, 3L);
        chat.getParticipants().add(contact);
        chatRepository.save(chat);

        testEntityManager.flush();
        testEntityManager.clear();

        assertThat(chatRepository.countParticipantInChat(1L, 3L)).isEqualTo(1);
    }
}
