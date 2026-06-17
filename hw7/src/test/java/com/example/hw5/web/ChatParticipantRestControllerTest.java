package com.example.hw5.web;

import com.example.hw5.config.SecurityConfig;
import com.example.hw5.domain.Contact;
import com.example.hw5.security.ChatAccessService;
import com.example.hw5.service.ChatParticipantService;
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

@WebFluxTest(ChatParticipantRestController.class)
@Import({RestExceptionHandler.class, SecurityConfig.class})
@WithMockUser
class ChatParticipantRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ChatParticipantService participantService;

    @MockBean
    private ChatAccessService chatAccessService;

    @Test
    void listReturnsParticipants() {
        when(chatAccessService.ensureParticipant(1L)).thenReturn(Mono.empty());
        when(participantService.listParticipants(1L))
                .thenReturn(Flux.just(new Contact(2L, "Bob", "bob@example.com", "+2", 2L, "bob", java.util.Set.of("ROLE_USER"))));

        webTestClient.get().uri("/api/chats/1/participants")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("Bob");
    }

    @Test
    void addReturnsNoContent() {
        when(chatAccessService.ensureOwner(1L)).thenReturn(Mono.empty());
        when(participantService.addParticipant(1L, 2L)).thenReturn(Mono.empty());

        webTestClient.post().uri("/api/chats/1/participants")
                .bodyValue(new Request(2L))
                .exchange()
                .expectStatus().isNoContent();

        verify(participantService).addParticipant(1L, 2L);
    }

    @Test
    void removeReturnsNoContent() {
        when(chatAccessService.ensureOwner(1L)).thenReturn(Mono.empty());
        when(participantService.removeParticipant(1L, 2L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/chats/1/participants/2")
                .exchange()
                .expectStatus().isNoContent();

        verify(participantService).removeParticipant(ArgumentMatchers.eq(1L), ArgumentMatchers.eq(2L));
    }

    private record Request(Long contactId) {
    }
}
