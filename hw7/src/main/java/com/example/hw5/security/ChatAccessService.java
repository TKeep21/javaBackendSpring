package com.example.hw5.security;

import com.example.hw5.exception.NotFoundException;
import com.example.hw5.repository.ChatRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ChatAccessService {

    private final ChatRepository chatRepository;
    private final CurrentUserService currentUserService;

    public ChatAccessService(ChatRepository chatRepository, CurrentUserService currentUserService) {
        this.chatRepository = chatRepository;
        this.currentUserService = currentUserService;
    }

    public Mono<Void> ensureParticipant(Long chatId) {
        return currentUserService.currentContactId()
                .flatMap(contactId -> chatRepository.countParticipantInChat(chatId, contactId))
                .flatMap(count -> count > 0
                        ? Mono.empty()
                        : Mono.error(new AccessDeniedException("Доступ к чату есть только у его участников")));
    }

    public Mono<Void> ensureOwner(Long chatId) {
        return Mono.zip(
                        chatRepository.findById(chatId)
                                .switchIfEmpty(Mono.error(new NotFoundException("Чат с id=" + chatId + " не найден"))),
                        currentUserService.currentContactId()
                )
                .flatMap(tuple -> tuple.getT1().getOwnerId().equals(tuple.getT2())
                        ? Mono.empty()
                        : Mono.error(new AccessDeniedException("Управлять участниками может только владелец чата")));
    }

    public Mono<Void> ensureOwnerOrAdmin(Long chatId) {
        return currentUserService.isCurrentUserAdmin()
                .flatMap(admin -> admin ? Mono.empty() : ensureOwner(chatId));
    }
}
