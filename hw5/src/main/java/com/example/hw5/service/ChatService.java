package com.example.hw5.service;

import com.example.hw5.domain.Chat;
import com.example.hw5.domain.ChatDetails;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.RepositoryException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatParticipantRepository;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;
    private final ChatParticipantRepository participantRepository;

    public ChatService(ChatRepository chatRepository,
                       ContactRepository contactRepository,
                       ChatParticipantRepository participantRepository) {
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
        this.participantRepository = participantRepository;
    }

    @Transactional
    public ChatDetails create(String title, String description, Long ownerId) {
        validateText(title, "Название чата");
        validateId(ownerId, "ID владельца");
        ensureOwnerExists(ownerId);
        try {
            Chat created = chatRepository.create(new Chat(null, title.trim(), nullableTrim(description), ownerId));
            return getById(created.id());
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при создании чата", e);
        }
    }

    @Transactional(readOnly = true)
    public ChatDetails getById(Long id) {
        validateId(id, "ID чата");
        try {
            return chatRepository.findDetailedById(id)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + id + " не найден"));
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении чата", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ChatDetails> getAll() {
        try {
            return chatRepository.findAllDetailed();
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении списка чатов", e);
        }
    }

    @Transactional
    public ChatDetails update(Long id, String title, String description, Long ownerId) {
        validateId(id, "ID чата");
        validateText(title, "Название чата");
        validateId(ownerId, "ID владельца");
        ensureOwnerExists(ownerId);
        try {
            Chat updated = chatRepository.update(new Chat(id, title.trim(), nullableTrim(description), ownerId));
            if (updated == null) {
                throw new NotFoundException("Чат с id=" + id + " не найден");
            }
            return getById(updated.id());
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при обновлении чата", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        validateId(id, "ID чата");
        if (!chatRepository.existsById(id)) {
            throw new NotFoundException("Чат с id=" + id + " не найден");
        }
        try {
            participantRepository.removeByChatId(id);
            chatRepository.deleteById(id);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при удалении чата", e);
        }
    }

    private void ensureOwnerExists(Long ownerId) {
        if (!contactRepository.existsById(ownerId)) {
            throw new ValidationException("Контакт-владелец с id=" + ownerId + " не найден");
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
