package com.example.hw5.web;

import com.example.hw5.config.SecurityConfig;
import com.example.hw5.domain.Contact;
import com.example.hw5.service.ContactService;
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

@WebFluxTest(ContactRestController.class)
@Import({RestExceptionHandler.class, SecurityConfig.class})
@WithMockUser(roles = "ADMIN")
class ContactRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ContactService contactService;

    @Test
    void getAllReturnsContacts() {
        when(contactService.getAll()).thenReturn(Flux.just(contact(1L, "Alice", "alice@example.com", "+1")));

        webTestClient.get().uri("/api/contacts")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].email").isEqualTo("alice@example.com");
    }

    @Test
    void getByIdReturnsContact() {
        when(contactService.getById(3L)).thenReturn(Mono.just(contact(3L, "Bob", "bob@example.com", "+2")));

        webTestClient.get().uri("/api/contacts/3")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Bob");
    }

    @Test
    void createReturnsCreated() {
        when(contactService.create("Kate", "kate@example.com", "+3", "kate", "secret", java.util.Set.of("ROLE_USER")))
                .thenReturn(Mono.just(contact(7L, "Kate", "kate@example.com", "+3")));

        webTestClient.post().uri("/api/contacts")
                .bodyValue(new Request("Kate", "kate@example.com", "+3", "kate", "secret", java.util.Set.of("ROLE_USER")))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(7);
    }

    @Test
    void updateReturnsUpdated() {
        when(contactService.update(7L, "Kate2", "kate2@example.com", "+4", "kate2", "", java.util.Set.of("ROLE_USER")))
                .thenReturn(Mono.just(contact(7L, "Kate2", "kate2@example.com", "+4")));

        webTestClient.put().uri("/api/contacts/7")
                .bodyValue(new Request("Kate2", "kate2@example.com", "+4", "kate2", "", java.util.Set.of("ROLE_USER")))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.phone").isEqualTo("+4");
    }

    @Test
    void deleteReturnsNoContent() {
        when(contactService.delete(4L)).thenReturn(Mono.empty());

        webTestClient.delete().uri("/api/contacts/4")
                .exchange()
                .expectStatus().isNoContent();

        verify(contactService).delete(ArgumentMatchers.eq(4L));
    }

    private Contact contact(Long id, String name, String email, String phone) {
        return new Contact(id, name, email, phone, id, name.toLowerCase(), java.util.Set.of("ROLE_USER"));
    }

    private record Request(String name, String email, String phone, String username, String password, java.util.Set<String> roles) {
    }
}
