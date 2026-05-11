package com.example.hw5.service;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.repository.JpaChatParticipantRepository;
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
        JpaChatRepository.class,
        JpaChatParticipantRepository.class,
        JpaContactRepository.class,
        ChatService.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ChatServiceLazySafetyTest {

    @Autowired
    private ChatService chatService;

    @Test
    void returnsDetachedSafeDtoForSingleChat() {
        ChatDetails details = chatService.getById(1L);

        assertDoesNotThrow(details::ownerName);
        assertDoesNotThrow(details::participantsCount);
        assertThat(details.ownerName()).isEqualTo("Alice");
    }

    @Test
    void returnsDetachedSafeDtoListForChats() {
        List<ChatDetails> chats = chatService.getAll();

        assertThat(chats).isNotEmpty();
        assertDoesNotThrow(() -> chats.forEach(chat -> {
            chat.ownerName();
            chat.participantsCount();
        }));
    }
}
