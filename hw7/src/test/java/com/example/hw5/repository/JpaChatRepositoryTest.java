package com.example.hw5.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@DataR2dbcTest(properties = {
        "spring.sql.init.mode=always",
        "spring.r2dbc.url=r2dbc:h2:mem:///chat-repository-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
class JpaChatRepositoryTest {

    @Autowired
    private ChatRepository chatRepository;

    @Test
    void findAllDetailsReturnsOwnerAndParticipantsCount() {
        StepVerifier.create(chatRepository.findAllDetails().collectList())
                .assertNext(chats -> {
                    assertThat(chats).isNotEmpty();
                    assertThat(chats).anyMatch(chat -> chat.id() == 1L
                            && chat.ownerName().equals("Alice")
                            && chat.participantsCount() >= 2);
                })
                .verifyComplete();
    }

    @Test
    void participantQueriesWork() {
        StepVerifier.create(chatRepository.findParticipantContacts(1L).collectList())
                .assertNext(participants -> assertThat(participants)
                        .extracting("id")
                        .contains(1L, 2L))
                .verifyComplete();

        StepVerifier.create(chatRepository.countParticipantInChat(1L, 2L))
                .expectNext(1L)
                .verifyComplete();
    }

    @Test
    void addParticipantStoresJoinRow() {
        StepVerifier.create(chatRepository.addParticipant(1L, 3L)
                        .then(chatRepository.countParticipantInChat(1L, 3L)))
                .expectNext(1L)
                .verifyComplete();
    }
}
