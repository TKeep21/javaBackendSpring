package com.example.hw5.web;

import com.example.hw5.domain.Contact;
import com.example.hw5.service.ContactService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(ContactRestController.class)
@Import(RestExceptionHandler.class)
class ContactRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ContactService contactService;

    @Test
    void getAllReturnsContacts() {
        when(contactService.getAll()).thenReturn(Flux.just(new Contact(1L, "Alice", "alice@example.com", "+1")));

        webTestClient.get().uri("/api/contacts")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].email").isEqualTo("alice@example.com");
    }

    @Test
    void getByIdReturnsContact() {
        when(contactService.getById(3L)).thenReturn(Mono.just(new Contact(3L, "Bob", "bob@example.com", "+2")));

        webTestClient.get().uri("/api/contacts/3")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Bob");
    }

    @Test
    void createReturnsCreated() {
        when(contactService.create("Kate", "kate@example.com", "+3"))
                .thenReturn(Mono.just(new Contact(7L, "Kate", "kate@example.com", "+3")));

        webTestClient.post().uri("/api/contacts")
                .bodyValue(new Request("Kate", "kate@example.com", "+3"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(7);
    }

    @Test
    void updateReturnsUpdated() {
        when(contactService.update(7L, "Kate2", "kate2@example.com", "+4"))
                .thenReturn(Mono.just(new Contact(7L, "Kate2", "kate2@example.com", "+4")));

        webTestClient.put().uri("/api/contacts/7")
                .bodyValue(new Request("Kate2", "kate2@example.com", "+4"))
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

    private record Request(String name, String email, String phone) {
    }
}
