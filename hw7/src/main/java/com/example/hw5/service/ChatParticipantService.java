package com.example.hw5.service;

import com.example.hw5.domain.Contact;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ChatParticipantService {

    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;

    public ChatParticipantService(ChatRepository chatRepository,
                                  ContactRepository contactRepository) {
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public Mono<Void> addParticipant(Long chatId, Long contactId) {
        return Mono.defer(() -> {
            validateId(chatId, "ID чата");
            validateId(contactId, "ID контакта");
            return Mono.zip(
                            chatRepository.existsById(chatId),
                            contactRepository.existsById(contactId),
                            chatRepository.countParticipantInChat(chatId, contactId)
                    )
                    .flatMap(checks -> {
                        if (!checks.getT1()) {
                            return Mono.error(new NotFoundException("Чат с id=" + chatId + " не найден"));
                        }
                        if (!checks.getT2()) {
                            return Mono.error(new NotFoundException("Контакт с id=" + contactId + " не найден"));
                        }
                        if (checks.getT3() > 0) {
                            return Mono.error(new ValidationException("Контакт уже является участником чата"));
                        }
                        return chatRepository.addParticipant(chatId, contactId);
                    });
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при добавлении участника", e));
    }

    @Transactional
    public Mono<Void> removeParticipant(Long chatId, Long contactId) {
        return Mono.defer(() -> {
            validateId(chatId, "ID чата");
            validateId(contactId, "ID контакта");
            return Mono.zip(chatRepository.existsById(chatId), contactRepository.existsById(contactId))
                    .flatMap(checks -> {
                        if (!checks.getT1()) {
                            return Mono.error(new NotFoundException("Чат с id=" + chatId + " не найден"));
                        }
                        if (!checks.getT2()) {
                            return Mono.error(new NotFoundException("Контакт с id=" + contactId + " не найден"));
                        }
                        return chatRepository.removeParticipant(chatId, contactId)
                                .flatMap(rowsUpdated -> rowsUpdated > 0
                                        ? Mono.<Void>empty()
                                        : Mono.error(new NotFoundException("Участник не найден в этом чате")));
                    });
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при удалении участника", e));
    }

    @Transactional
    public Flux<Contact> listParticipants(Long chatId) {
        return Flux.defer(() -> {
            validateId(chatId, "ID чата");
            return chatRepository.existsById(chatId)
                    .flatMapMany(exists -> exists
                            ? chatRepository.findParticipantContacts(chatId)
                            : Flux.error(new NotFoundException("Чат с id=" + chatId + " не найден")));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении участников чата", e));
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new ValidationException(fieldName + " должен быть положительным");
        }
    }
}
