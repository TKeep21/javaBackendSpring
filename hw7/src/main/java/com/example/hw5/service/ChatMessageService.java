package com.example.hw5.service;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.entity.ChatMessageEntity;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.report.service.ReportEventPublisher;
import com.example.hw5.repository.ChatMessageRepository;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;
    private final ReportEventPublisher reportEventPublisher;

    public ChatMessageService(ChatMessageRepository chatMessageRepository,
                              ChatRepository chatRepository,
                              ContactRepository contactRepository,
                              ObjectProvider<ReportEventPublisher> reportEventPublisher) {
        this.chatMessageRepository = chatMessageRepository;
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
        this.reportEventPublisher = reportEventPublisher.getIfAvailable(() -> ReportEventPublisher.NOOP);
    }

    @Transactional
    public Mono<ChatMessage> create(Long chatId, Long authorId, String content) {
        return Mono.defer(() -> {
            validateId(chatId, "ID чата");
            validateId(authorId, "ID автора");
            validateText(content, "Текст сообщения");
            return Mono.zip(
                            chatRepository.existsById(chatId),
                            contactRepository.existsById(authorId),
                            chatRepository.countParticipantInChat(chatId, authorId)
                    )
                    .flatMap(checks -> {
                        if (!checks.getT1()) {
                            return Mono.error(new NotFoundException("Чат с id=" + chatId + " не найден"));
                        }
                        if (!checks.getT2()) {
                            return Mono.error(new NotFoundException("Контакт с id=" + authorId + " не найден"));
                        }
                        Mono<Void> ensureParticipant = checks.getT3() > 0
                                ? Mono.empty()
                                : chatRepository.addParticipant(chatId, authorId);
                        ChatMessageEntity entity = new ChatMessageEntity();
                        entity.setChatId(chatId);
                        entity.setAuthorId(authorId);
                        entity.setContent(content.trim());
                        entity.setCreatedAt(LocalDateTime.now());
                        return ensureParticipant
                                .then(chatMessageRepository.save(entity))
                                .flatMap(saved -> getById(saved.getId()))
                                .flatMap(message -> publishEvent("MESSAGE_CREATED", "MESSAGE", message.id(), message)
                                        .thenReturn(message));
                    });
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при создании сообщения", e));
    }

    @Transactional
    public Mono<ChatMessage> getById(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID сообщения");
            return chatMessageRepository.findDomainById(id)
                    .switchIfEmpty(Mono.error(new NotFoundException("Сообщение с id=" + id + " не найдено")));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении сообщения", e));
    }

    @Transactional
    public Flux<ChatMessage> getByChatId(Long chatId) {
        return Flux.defer(() -> {
            validateId(chatId, "ID чата");
            return chatRepository.existsById(chatId)
                    .flatMapMany(exists -> exists
                            ? chatMessageRepository.findAllByChatIdOrderByCreatedAt(chatId)
                            : Flux.error(new NotFoundException("Чат с id=" + chatId + " не найден")));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении сообщений чата", e));
    }

    @Transactional
    public Mono<ChatMessage> update(Long id, String content) {
        return Mono.defer(() -> {
            validateId(id, "ID сообщения");
            validateText(content, "Текст сообщения");
            return chatMessageRepository.findById(id)
                    .switchIfEmpty(Mono.error(new NotFoundException("Сообщение с id=" + id + " не найдено")))
                    .flatMap(entity -> {
                        entity.setContent(content.trim());
                        return chatMessageRepository.save(entity);
                    })
                    .flatMap(saved -> getById(saved.getId()))
                    .flatMap(message -> publishEvent("MESSAGE_UPDATED", "MESSAGE", message.id(), message)
                            .thenReturn(message));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при обновлении сообщения", e));
    }

    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID сообщения");
            return chatMessageRepository.existsById(id)
                    .flatMap(exists -> exists
                            ? chatMessageRepository.deleteById(id)
                                    .then(publishEvent("MESSAGE_DELETED", "MESSAGE", id, new DeletedPayload(id)))
                            : Mono.error(new NotFoundException("Сообщение с id=" + id + " не найдено")));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при удалении сообщения", e));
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

    private record DeletedPayload(Long id) {
    }
}
