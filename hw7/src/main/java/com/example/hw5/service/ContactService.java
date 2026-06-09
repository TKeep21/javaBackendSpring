package com.example.hw5.service;

import com.example.hw5.domain.Contact;
import com.example.hw5.entity.ContactEntity;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final ChatRepository chatRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ReportEventPublisher reportEventPublisher;

    public ContactService(ContactRepository contactRepository,
                          ChatRepository chatRepository,
                          ChatMessageRepository chatMessageRepository,
                          ObjectProvider<ReportEventPublisher> reportEventPublisher) {
        this.contactRepository = contactRepository;
        this.chatRepository = chatRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.reportEventPublisher = reportEventPublisher.getIfAvailable(() -> ReportEventPublisher.NOOP);
    }

    @Transactional
    public Mono<Contact> create(String name, String email, String phone) {
        return Mono.defer(() -> {
            validateText(name, "Имя контакта");
            validateText(email, "Email");
            validateText(phone, "Телефон");
            ContactEntity entity = new ContactEntity();
            entity.setName(name.trim());
            entity.setEmail(email.trim());
            entity.setPhone(phone.trim());
            return contactRepository.save(entity)
                    .map(this::toDomain)
                    .flatMap(contact -> publishEvent("CONTACT_CREATED", "CONTACT", contact.id(), contact)
                            .thenReturn(contact));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при создании контакта", e));
    }

    @Transactional
    public Mono<Contact> getById(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID контакта");
            return contactRepository.findById(id)
                    .switchIfEmpty(Mono.error(new NotFoundException("Контакт с id=" + id + " не найден")))
                    .map(this::toDomain);
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении контакта", e));
    }

    @Transactional
    public Flux<Contact> getAll() {
        return contactRepository.findAllByOrderByIdAsc()
                .map(this::toDomain)
                .onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении списка контактов", e));
    }

    @Transactional
    public Mono<Contact> update(Long id, String name, String email, String phone) {
        return Mono.defer(() -> {
            validateId(id, "ID контакта");
            validateText(name, "Имя контакта");
            validateText(email, "Email");
            validateText(phone, "Телефон");
            return contactRepository.findById(id)
                    .switchIfEmpty(Mono.error(new NotFoundException("Контакт с id=" + id + " не найден")))
                    .flatMap(entity -> {
                        entity.setName(name.trim());
                        entity.setEmail(email.trim());
                        entity.setPhone(phone.trim());
                        return contactRepository.save(entity);
                    })
                    .map(this::toDomain)
                    .flatMap(contact -> publishEvent("CONTACT_UPDATED", "CONTACT", contact.id(), contact)
                            .thenReturn(contact));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при обновлении контакта", e));
    }

    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID контакта");
            return Mono.zip(
                            contactRepository.existsById(id),
                            chatRepository.countByOwnerId(id),
                            chatMessageRepository.countByAuthorId(id)
                    )
                    .flatMap(checks -> {
                        if (!checks.getT1()) {
                            return Mono.error(new NotFoundException("Контакт с id=" + id + " не найден"));
                        }
                        if (checks.getT2() > 0) {
                            return Mono.error(new ValidationException("Нельзя удалить контакт: он владеет чатами"));
                        }
                        if (checks.getT3() > 0) {
                            return Mono.error(new ValidationException("Нельзя удалить контакт: у него есть сообщения в чатах"));
                        }
                        return contactRepository.deleteById(id)
                                .then(publishEvent("CONTACT_DELETED", "CONTACT", id, new DeletedPayload(id)));
                    });
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при удалении контакта", e));
    }

    private Mono<Void> publishEvent(String eventType, String aggregateType, Long aggregateId, Object payload) {
        return reportEventPublisher.publish(eventType, aggregateType, aggregateId, payload);
    }

    private Contact toDomain(ContactEntity entity) {
        return new Contact(entity.getId(), entity.getName(), entity.getEmail(), entity.getPhone());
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
