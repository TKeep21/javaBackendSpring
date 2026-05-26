package com.example.hw5.repository;

import com.example.hw5.entity.ChatMessageEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataR2dbcTest(properties = {
        "spring.sql.init.mode=always",
        "spring.r2dbc.url=r2dbc:h2:mem:///chat-message-repository-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class JpaChatMessageRepositoryTest {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Test
    void saveAndFindByChatIdWithAuthorJoined() {
        ChatMessageEntity message = new ChatMessageEntity();
        message.setChatId(1L);
        message.setAuthorId(1L);
        message.setContent("New test message");
        message.setCreatedAt(LocalDateTime.now());

        StepVerifier.create(chatMessageRepository.save(message)
                        .flatMap(saved -> Mono.zip(
                                chatMessageRepository.findAllByChatIdOrderByCreatedAt(1L).collectList(),
                                chatMessageRepository.findDomainById(saved.getId())
                        )))
                .assertNext(result -> {
                    assertThat(result.getT1()).anyMatch(item -> item.content().equals("New test message")
                            && item.authorName().equals("Alice"));
                    assertThat(result.getT2().authorName()).isEqualTo("Alice");
                    assertThat(result.getT2().chatId()).isEqualTo(1L);
                })
                .verifyComplete();
    }
}
