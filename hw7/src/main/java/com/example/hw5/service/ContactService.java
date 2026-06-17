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
import com.example.hw5.security.UserAccountService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final ChatRepository chatRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserAccountService userAccountService;
    private final ReportEventPublisher reportEventPublisher;

    public ContactService(ContactRepository contactRepository,
                          ChatRepository chatRepository,
                          ChatMessageRepository chatMessageRepository,
                          UserAccountService userAccountService,
                          ObjectProvider<ReportEventPublisher> reportEventPublisher) {
        this.contactRepository = contactRepository;
        this.chatRepository = chatRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.userAccountService = userAccountService;
        this.reportEventPublisher = reportEventPublisher.getIfAvailable(() -> ReportEventPublisher.NOOP);
    }

    @Transactional
    public Mono<Contact> create(String name, String email, String phone, String username, String password, Set<String> roles) {
        return Mono.defer(() -> {
            validateText(name, "Имя контакта");
            validateText(email, "Email");
            validateText(phone, "Телефон");
            return userAccountService.createUserWithContact(username, password, name, email, phone, roles)
                    .flatMap(this::toDomain)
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
                    .flatMap(this::toDomain);
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении контакта", e));
    }

    @Transactional
    public Flux<Contact> getAll() {
        return contactRepository.findAllByOrderByIdAsc()
                .flatMap(this::toDomain)
                .onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при получении списка контактов", e));
    }

    @Transactional
    public Mono<Contact> update(Long id, String name, String email, String phone, String username, String password, Set<String> roles) {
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
                        return userAccountService.updateUserAndContact(entity, username, password, roles);
                    })
                    .flatMap(this::toDomain)
                    .flatMap(contact -> publishEvent("CONTACT_UPDATED", "CONTACT", contact.id(), contact)
                            .thenReturn(contact));
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при обновлении контакта", e));
    }

    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.defer(() -> {
            validateId(id, "ID контакта");
            return Mono.zip(
                            contactRepository.findById(id)
                                    .switchIfEmpty(Mono.error(new NotFoundException("Контакт с id=" + id + " не найден"))),
                            chatRepository.countByOwnerId(id),
                            chatMessageRepository.countByAuthorId(id)
                    )
                    .flatMap(checks -> {
                        if (checks.getT2() > 0) {
                            return Mono.error(new ValidationException("Нельзя удалить контакт: он владеет чатами"));
                        }
                        if (checks.getT3() > 0) {
                            return Mono.error(new ValidationException("Нельзя удалить контакт: у него есть сообщения в чатах"));
                        }
                        Long userId = checks.getT1().getUserId();
                        return contactRepository.deleteById(id)
                                .then(userAccountService.deleteUser(userId))
                                .then(publishEvent("CONTACT_DELETED", "CONTACT", id, new DeletedPayload(id)));
                    });
        }).onErrorMap(DataAccessException.class, e -> new ServiceException("Ошибка при удалении контакта", e));
    }

    private Mono<Void> publishEvent(String eventType, String aggregateType, Long aggregateId, Object payload) {
        return reportEventPublisher.publish(eventType, aggregateType, aggregateId, payload);
    }

    private Mono<Contact> toDomain(ContactEntity entity) {
        return userAccountService.findById(entity.getUserId())
                .map(user -> new Contact(
                        entity.getId(),
                        entity.getName(),
                        entity.getEmail(),
                        entity.getPhone(),
                        entity.getUserId(),
                        user.username(),
                        user.roles()
                ));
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
