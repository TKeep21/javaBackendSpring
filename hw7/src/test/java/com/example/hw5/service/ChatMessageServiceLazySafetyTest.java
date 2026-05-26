package com.example.hw5.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.context.annotation.Import;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@DataR2dbcTest(properties = {
        "spring.sql.init.mode=always",
        "spring.r2dbc.url=r2dbc:h2:mem:///chat-message-service-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@Import(ChatMessageService.class)
class ChatMessageServiceLazySafetyTest {

    @Autowired
    private ChatMessageService chatMessageService;

    @Test
    void returnsDetachedSafeMessagesByChat() {
        StepVerifier.create(chatMessageService.getByChatId(1L).collectList())
                .assertNext(messages -> {
                    assertThat(messages).isNotEmpty();
                    assertDoesNotThrow(() -> messages.forEach(message -> {
                        message.authorName();
                        message.content();
                        message.createdAt();
                    }));
                    assertThat(messages.get(0).authorName()).isNotBlank();
                })
                .verifyComplete();
    }
}
