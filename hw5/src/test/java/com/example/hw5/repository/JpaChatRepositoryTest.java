package com.example.hw5.repository;

import com.example.hw5.domain.ChatDetails;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
@Import({JpaChatRepository.class, JpaChatParticipantRepository.class})
class JpaChatRepositoryTest {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatParticipantRepository chatParticipantRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void findAllDetailedReturnsOwnerAndParticipantsCount() {
        List<ChatDetails> chats = chatRepository.findAllDetailed();

        assertThat(chats).isNotEmpty();
        assertThat(chats).anyMatch(chat -> chat.id() == 1L && chat.ownerName().equals("Alice") && chat.participantsCount() == 2);
    }

    @Test
    void removeByChatIdClearsParticipants() {
        int removed = chatParticipantRepository.removeByChatId(1L);
        testEntityManager.flush();
        testEntityManager.clear();

        List<?> rows = testEntityManager.getEntityManager()
                .createNativeQuery("select * from chat_participants where chat_id = 1")
                .getResultList();

        assertThat(removed).isEqualTo(2);
        assertThat(rows).isEmpty();
    }
}
