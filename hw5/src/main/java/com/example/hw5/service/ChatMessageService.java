package com.example.hw5.service;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.RepositoryException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatMessageRepository;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;

    public ChatMessageService(ChatMessageRepository chatMessageRepository,
                              ChatRepository chatRepository,
                              ContactRepository contactRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public ChatMessage create(Long chatId, Long authorId, String content) {
        validateId(chatId, "ID чата");
        validateId(authorId, "ID автора");
        validateText(content, "Текст сообщения");
        ensureChatExists(chatId);
        ensureAuthorExists(authorId);
        try {
            return chatMessageRepository.create(new ChatMessage(null, chatId, authorId, null, content.trim(), LocalDateTime.now()));
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при создании сообщения", e);
        }
    }

    @Transactional(readOnly = true)
    public ChatMessage getById(Long id) {
        validateId(id, "ID сообщения");
        try {
            return chatMessageRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Сообщение с id=" + id + " не найдено"));
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении сообщения", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getByChatId(Long chatId) {
        validateId(chatId, "ID чата");
        ensureChatExists(chatId);
        try {
            return chatMessageRepository.findByChatId(chatId);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении сообщений чата", e);
        }
    }

    @Transactional
    public ChatMessage update(Long id, String content) {
        validateId(id, "ID сообщения");
        validateText(content, "Текст сообщения");
        if (!chatMessageRepository.existsById(id)) {
            throw new NotFoundException("Сообщение с id=" + id + " не найдено");
        }
        try {
            ChatMessage updated = chatMessageRepository.update(new ChatMessage(id, null, null, null, content.trim(), null));
            if (updated == null) {
                throw new NotFoundException("Сообщение с id=" + id + " не найдено");
            }
            return updated;
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при обновлении сообщения", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        validateId(id, "ID сообщения");
        if (!chatMessageRepository.existsById(id)) {
            throw new NotFoundException("Сообщение с id=" + id + " не найдено");
        }
        try {
            chatMessageRepository.deleteById(id);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при удалении сообщения", e);
        }
    }

    private void ensureChatExists(Long chatId) {
        if (!chatRepository.existsById(chatId)) {
            throw new NotFoundException("Чат с id=" + chatId + " не найден");
        }
    }

    private void ensureAuthorExists(Long authorId) {
        if (!contactRepository.existsById(authorId)) {
            throw new NotFoundException("Контакт с id=" + authorId + " не найден");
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
