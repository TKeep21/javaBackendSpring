package com.example.hw5.repository;

import com.example.hw5.domain.Contact;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChatRepositoryCustom {

    Mono<Long> countParticipantInChat(Long chatId, Long contactId);

    Flux<Contact> findParticipantContacts(Long chatId);

    Mono<Void> addParticipant(Long chatId, Long contactId);

    Mono<Long> removeParticipant(Long chatId, Long contactId);

    Mono<Void> removeParticipantsByChatId(Long chatId);
}
