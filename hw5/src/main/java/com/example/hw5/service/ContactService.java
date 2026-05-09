package com.example.hw5.service;

import com.example.hw5.domain.Contact;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.RepositoryException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final ChatRepository chatRepository;

    public ContactService(ContactRepository contactRepository, ChatRepository chatRepository) {
        this.contactRepository = contactRepository;
        this.chatRepository = chatRepository;
    }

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

    public Contact getById(Long id) {
        validateId(id, "ID контакта");
        try {
            return contactRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Контакт с id=" + id + " не найден"));
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении контакта", e);
        }
    }

    public List<Contact> getAll() {
        try {
            return contactRepository.findAll();
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении списка контактов", e);
        }
    }

    public Contact update(Long id, String name, String email, String phone) {
        validateId(id, "ID контакта");
        validateText(name, "Имя контакта");
        validateText(email, "Email");
        validateText(phone, "Телефон");
        getById(id);
        try {
            int updated = contactRepository.update(new Contact(id, name.trim(), email.trim(), phone.trim()));
            if (updated == 0) {
                throw new NotFoundException("Контакт с id=" + id + " не найден");
            }
            return getById(id);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при обновлении контакта", e);
        }
    }

    public void delete(Long id) {
        validateId(id, "ID контакта");
        getById(id);
        if (chatRepository.countByOwnerId(id) > 0) {
            throw new ValidationException("Нельзя удалить контакт: он владеет чатами");
        }
        try {
            int deleted = contactRepository.deleteById(id);
            if (deleted == 0) {
                throw new NotFoundException("Контакт с id=" + id + " не найден");
            }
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
