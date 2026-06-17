package com.example.hw5.web;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.config.SecurityConfig;
import com.example.hw5.security.ChatAccessService;
import com.example.hw5.security.CurrentUserService;
import com.example.hw5.service.ChatService;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(ChatRestController.class)
@Import({RestExceptionHandler.class, SecurityConfig.class})
@WithMockUser
class ChatRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ChatService chatService;

    @MockBean
    private ChatAccessService chatAccessService;

    @MockBean
    private CurrentUserService currentUserService;

    @Test
    void getAllReturnsChats() {
        when(chatService.getAll()).thenReturn(Flux.just(
                new ChatDetails(1L, "Backend", "Main", 10L, "Alice", 2)
        ));

        webTestClient.get().uri("/api/chats")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].ownerName").isEqualTo("Alice");
    }

    @Test
    void getByIdReturnsChat() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(chatService.getById(1L)).thenReturn(Mono.just(new ChatDetails(1L, "Backend", "Main", 10L, "Alice", 2)));

        webTestClient.get().uri("/api/chats/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Backend");
    }

    @Test
    void createReturnsCreated() {
        when(currentUserService.isCurrentUserAdmin()).thenReturn(Mono.just(true));
        when(chatService.create("New", "Desc", 10L))
                .thenReturn(Mono.just(new ChatDetails(5L, "New", "Desc", 10L, "Alice", 0)));

        webTestClient.post().uri("/api/chats")
                .bodyValue(new Request("New", "Desc", 10L))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(5);
    }

    @Test
    void updateReturnsUpdated() {
        when(chatAccessService.ensureOwnerOrAdmin(5L)).thenReturn(Mono.empty());
        when(currentUserService.isCurrentUserAdmin()).thenReturn(Mono.just(true));
        when(chatService.update(5L, "Renamed", "Desc2", 11L))
                .thenReturn(Mono.just(new ChatDetails(5L, "Renamed", "Desc2", 11L, "Bob", 1)));

        webTestClient.put().uri("/api/chats/5")
                .bodyValue(new Request("Renamed", "Desc2", 11L))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.ownerId").isEqualTo(11);
    }

    @Test
    void deleteReturnsNoContent() {
        when(chatAccessService.ensureOwnerOrAdmin(3L)).thenReturn(Mono.empty());
        when(chatService.delete(3L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/chats/3")
                .exchange()
                .expectStatus().isNoContent();

        verify(chatService).delete(ArgumentMatchers.eq(3L));
    }

    private record Request(String title, String description, Long ownerId) {
    }
}
