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
        "spring.r2dbc.url=r2dbc:h2:mem:///chat-service-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@Import(ChatService.class)
class ChatServiceLazySafetyTest {

    @Autowired
    private ChatService chatService;

    @Test
    void returnsDetachedSafeDtoForSingleChat() {
        StepVerifier.create(chatService.getById(1L))
                .assertNext(details -> {
                    assertDoesNotThrow(details::ownerName);
                    assertDoesNotThrow(details::participantsCount);
                    assertThat(details.ownerName()).isEqualTo("Alice");
                })
                .verifyComplete();
    }

    @Test
    void returnsDetachedSafeDtoListForChats() {
        StepVerifier.create(chatService.getAll().collectList())
                .assertNext(chats -> {
                    assertThat(chats).isNotEmpty();
                    assertDoesNotThrow(() -> chats.forEach(chat -> {
                        chat.ownerName();
                        chat.participantsCount();
                    }));
                })
                .verifyComplete();
    }
}
