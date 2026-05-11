package com.example.hw5.repository;

import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ChatMessageEntity;
import com.example.hw5.entity.ContactEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
class JpaChatMessageRepositoryTest {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    void saveAndFindByChatIdWithAuthorLoaded() {
        ChatEntity chat = testEntityManager.find(ChatEntity.class, 1L);
        ContactEntity author = testEntityManager.find(ContactEntity.class, 1L);

        ChatMessageEntity message = new ChatMessageEntity();
        message.setChat(chat);
        message.setAuthor(author);
        message.setContent("New test message");
        message.setCreatedAt(LocalDateTime.now());

        ChatMessageEntity saved = chatMessageRepository.save(message);
        testEntityManager.flush();
        testEntityManager.clear();

        List<ChatMessageEntity> messages = chatMessageRepository.findAllByChatIdOrderByCreatedAt(1L);
        ChatMessageEntity byId = chatMessageRepository.findByIdWithChatAndAuthor(saved.getId()).orElseThrow();

        assertThat(messages).anyMatch(item -> item.getContent().equals("New test message") && item.getAuthor().getName().equals("Alice"));
        assertThat(byId.getAuthor().getName()).isEqualTo("Alice");
        assertThat(byId.getChat().getId()).isEqualTo(1L);
    }
}
