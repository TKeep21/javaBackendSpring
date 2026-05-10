package com.example.hw5.repository;

import com.example.hw5.domain.ChatMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
@Import(JpaChatMessageRepository.class)
class JpaChatMessageRepositoryTest {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void createAndReadByChatId() {
        chatMessageRepository.create(new ChatMessage(null, 1L, 1L, null, "New test message", LocalDateTime.now()));
        testEntityManager.flush();
        testEntityManager.clear();

        List<ChatMessage> messages = chatMessageRepository.findByChatId(1L);

        assertThat(messages).isNotEmpty();
        assertThat(messages).anyMatch(message -> message.content().equals("New test message") && message.authorName().equals("Alice"));
    }
}
