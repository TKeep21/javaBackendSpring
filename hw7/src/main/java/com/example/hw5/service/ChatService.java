package com.example.hw5.service;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.report.service.ReportEventPublisher;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;
    private final ReportEventPublisher reportEventPublisher;

    public ChatService(ChatRepository chatRepository,
                       ContactRepository contactRepository,
                       ObjectProvider<ReportEventPublisher> reportEventPublisher) {
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
        this.reportEventPublisher = reportEventPublisher.getIfAvailable(() -> ReportEventPublisher.NOOP);
    }

    @Transactional
    public Mono<ChatDetails> create(String title, String description, Long ownerId) {
        return Mono.defer(() -> {
            validateText(title, "Название чата");
            validateId(ownerId, "ID владельца");
            return contactRepository.findById(ownerId)
                    .switchIfEmpty(Mono.error(new ValidationException("Контакт-владелец с id=" + ownerId + " не найден")))
                    .flatMap(owner -> {
                        ChatEntity chat = new ChatEntity();
                        chat.setTitle(title.trim());
                        chat.setDescription(nullableTrim(description));
                        chat.setOwnerId(owner.getId());
                        return chatRepository.save(chat);
                    })
                    .flatMap(saved -> getById(saved.getId()))
                    .flatMap(chat -> publishEvent("CHAT_CREATED", "CHAT", chat.id(), chat).thenReturn(chat));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при создании чата", e));
    }

    @Transactional
    public Mono<ChatDetails> getById(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID чата");
            return chatRepository.findDetailsById(id)
                    .switchIfEmpty(Mono.error(new NotFoundException("Чат с id=" + id + " не найден")));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении чата", e));
    }

    @Transactional
    public Flux<ChatDetails> getAll() {
        return chatRepository.findAllDetails()
                .onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении списка чатов", e));
    }

    @Transactional
    public Mono<ChatDetails> update(Long id, String title, String description, Long ownerId) {
        return Mono.defer(() -> {
            validateId(id, "ID чата");
            validateText(title, "Название чата");
            validateId(ownerId, "ID владельца");
            return Mono.zip(
                            chatRepository.findById(id)
                                    .switchIfEmpty(Mono.error(new NotFoundException("Чат с id=" + id + " не найден"))),
                            contactRepository.findById(ownerId)
                                    .switchIfEmpty(Mono.error(new ValidationException("Контакт-владелец с id=" + ownerId + " не найден")))
                    )
                    .flatMap(tuple -> {
                        ChatEntity entity = tuple.getT1();
                        ContactEntity owner = tuple.getT2();
                        entity.setTitle(title.trim());
                        entity.setDescription(nullableTrim(description));
                        entity.setOwnerId(owner.getId());
                        return chatRepository.save(entity);
                    })
                    .flatMap(saved -> getById(saved.getId()))
                    .flatMap(chat -> publishEvent("CHAT_UPDATED", "CHAT", chat.id(), chat).thenReturn(chat));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при обновлении чата", e));
    }

    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID чата");
            return chatRepository.findById(id)
                    .switchIfEmpty(Mono.error(new NotFoundException("Чат с id=" + id + " не найден")))
                    .flatMap(entity -> chatRepository.removeParticipantsByChatId(id)
                            .then(chatRepository.delete(entity))
                            .then(publishEvent("CHAT_DELETED", "CHAT", id, new DeletedPayload(id))));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при удалении чата", e));
    }

    private Mono<Void> publishEvent(String eventType, String aggregateType, Long aggregateId, Object payload) {
        return reportEventPublisher.publish(eventType, aggregateType, aggregateId, payload);
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new ValidationException(fieldName + " должен быть положительным");
        }
    }

    private void validateText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " не должен быть пустым");
        }
    }

    private String nullableTrim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record DeletedPayload(Long id) {
    }
}
