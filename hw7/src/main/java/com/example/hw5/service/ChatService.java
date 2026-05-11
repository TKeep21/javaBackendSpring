package com.example.hw5.service;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;

    public ChatService(ChatRepository chatRepository,
                       ContactRepository contactRepository) {
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public ChatDetails create(String title, String description, Long ownerId) {
        validateText(title, "Название чата");
        validateId(ownerId, "ID владельца");
        try {
            ContactEntity owner = contactRepository.findById(ownerId)
                    .orElseThrow(() -> new ValidationException("Контакт-владелец с id=" + ownerId + " не найден"));
            ChatEntity chat = new ChatEntity();
            chat.setTitle(title.trim());
            chat.setDescription(nullableTrim(description));
            chat.setOwner(owner);
            ChatEntity saved = chatRepository.save(chat);
            return getById(saved.getId());
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при создании чата", e);
        }
    }

    @Transactional(readOnly = true)
    public ChatDetails getById(Long id) {
        validateId(id, "ID чата");
        try {
            return chatRepository.findDetailsById(id)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + id + " не найден"));
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при получении чата", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ChatDetails> getAll() {
        try {
            return chatRepository.findAllDetails();
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при получении списка чатов", e);
        }
    }

    @Transactional
    public ChatDetails update(Long id, String title, String description, Long ownerId) {
        validateId(id, "ID чата");
        validateText(title, "Название чата");
        validateId(ownerId, "ID владельца");
        try {
            ChatEntity entity = chatRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + id + " не найден"));
            ContactEntity owner = contactRepository.findById(ownerId)
                    .orElseThrow(() -> new ValidationException("Контакт-владелец с id=" + ownerId + " не найден"));
            entity.setTitle(title.trim());
            entity.setDescription(nullableTrim(description));
            entity.setOwner(owner);
            chatRepository.save(entity);
            return getById(id);
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при обновлении чата", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        validateId(id, "ID чата");
        try {
            ChatEntity entity = chatRepository.findByIdWithParticipants(id)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + id + " не найден"));
            entity.getParticipants().clear();
            chatRepository.delete(entity);
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при удалении чата", e);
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

    private String nullableTrim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
