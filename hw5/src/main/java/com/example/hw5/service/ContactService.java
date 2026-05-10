package com.example.hw5.service;

import com.example.hw5.domain.Contact;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.RepositoryException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatMessageRepository;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final ChatRepository chatRepository;
    private final ChatMessageRepository chatMessageRepository;

    public ContactService(ContactRepository contactRepository,
                          ChatRepository chatRepository,
                          ChatMessageRepository chatMessageRepository) {
        this.contactRepository = contactRepository;
        this.chatRepository = chatRepository;
        this.chatMessageRepository = chatMessageRepository;
    }

    @Transactional
    public Contact create(String name, String email, String phone) {
        validateText(name, "Имя контакта");
        validateText(email, "Email");
        validateText(phone, "Телефон");
        try {
            return contactRepository.create(new Contact(null, name.trim(), email.trim(), phone.trim()));
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при создании контакта", e);
        }
    }

    @Transactional(readOnly = true)
    public Contact getById(Long id) {
        validateId(id, "ID контакта");
        try {
            return contactRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Контакт с id=" + id + " не найден"));
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении контакта", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Contact> getAll() {
        try {
            return contactRepository.findAll();
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении списка контактов", e);
        }
    }

    @Transactional
    public Contact update(Long id, String name, String email, String phone) {
        validateId(id, "ID контакта");
        validateText(name, "Имя контакта");
        validateText(email, "Email");
        validateText(phone, "Телефон");
        try {
            Contact updated = contactRepository.update(new Contact(id, name.trim(), email.trim(), phone.trim()));
            if (updated == null) {
                throw new NotFoundException("Контакт с id=" + id + " не найден");
            }
            return updated;
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при обновлении контакта", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        validateId(id, "ID контакта");
        if (!contactRepository.existsById(id)) {
            throw new NotFoundException("Контакт с id=" + id + " не найден");
        }
        if (chatRepository.countByOwnerId(id) > 0) {
            throw new ValidationException("Нельзя удалить контакт: он владеет чатами");
        }
        if (chatMessageRepository.countByAuthorId(id) > 0) {
            throw new ValidationException("Нельзя удалить контакт: у него есть сообщения в чатах");
        }
        try {
            contactRepository.deleteById(id);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при удалении контакта", e);
        }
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
}
