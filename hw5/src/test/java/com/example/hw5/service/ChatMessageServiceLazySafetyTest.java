package com.example.hw5.service;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.repository.JpaChatMessageRepository;
import com.example.hw5.repository.JpaChatRepository;
import com.example.hw5.repository.JpaContactRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.sql.init.mode=always"
})
@Import({
        JpaChatMessageRepository.class,
        JpaChatRepository.class,
        JpaContactRepository.class,
        ChatMessageService.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ChatMessageServiceLazySafetyTest {

    @Autowired
    private ChatMessageService chatMessageService;

    @Test
    void returnsDetachedSafeMessagesByChat() {
        List<ChatMessage> messages = chatMessageService.getByChatId(1L);

        assertThat(messages).isNotEmpty();
        assertDoesNotThrow(() -> messages.forEach(message -> {
            message.authorName();
            message.content();
            message.createdAt();
        }));
        assertThat(messages.get(0).authorName()).isNotBlank();
    }
}
