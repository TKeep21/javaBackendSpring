package com.example.hw5.web;

import com.example.hw5.config.SecurityConfig;
import com.example.hw5.domain.ChatMessage;
import com.example.hw5.security.ChatAccessService;
import com.example.hw5.security.CurrentUserService;
import com.example.hw5.service.ChatMessageService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(ChatMessageRestController.class)
@Import({RestExceptionHandler.class, SecurityConfig.class})
@WithMockUser
class ChatMessageRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ChatMessageService chatMessageService;

    @MockBean
    private ChatAccessService chatAccessService;

    @MockBean
    private CurrentUserService currentUserService;

    @Test
    void listByChatReturnsMessages() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(chatMessageService.getByChatId(1L)).thenReturn(Flux.just(message(9L, "Hi")));

        webTestClient.get().uri("/api/chats/1/messages")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(9)
                .jsonPath("$[0].content").isEqualTo("Hi");
    }

    @Test
    void getByIdReturnsMessage() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(chatMessageService.getById(9L)).thenReturn(Mono.just(message(9L, "Hi")));

        webTestClient.get().uri("/api/messages/9")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.authorName").isEqualTo("Alice");
    }

    @Test
    void createReturnsCreated() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(currentUserService.currentContactId()).thenReturn(Mono.just(2L));
        when(chatMessageService.create(1L, 2L, "Hello")).thenReturn(Mono.just(message(11L, "Hello")));

        webTestClient.post().uri("/api/chats/1/messages")
                .bodyValue(new CreateRequest(2L, "Hello"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(11);
    }

    @Test
    void updateReturnsMessage() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(chatMessageService.getById(11L)).thenReturn(Mono.just(message(11L, "Before")));
        when(chatMessageService.update(11L, "Edited")).thenReturn(Mono.just(message(11L, "Edited")));

        webTestClient.put().uri("/api/messages/11")
                .bodyValue(new UpdateRequest("Edited"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isEqualTo("Edited");
    }

    @Test
    void deleteReturnsNoContent() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(chatMessageService.getById(11L)).thenReturn(Mono.just(message(11L, "Before")));
        when(chatMessageService.delete(11L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/messages/11")
                .exchange()
                .expectStatus().isNoContent();

        verify(chatMessageService).delete(ArgumentMatchers.eq(11L));
    }

    private ChatMessage message(Long id, String content) {
        return new ChatMessage(id, 1L, 2L, "Alice", content, LocalDateTime.of(2026, 5, 18, 10, 0));
    }

    private record CreateRequest(Long authorId, String content) {
    }

    private record UpdateRequest(String content) {
    }
}
