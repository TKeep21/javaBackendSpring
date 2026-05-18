package com.example.hw5.service;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.entity.ChatEntity;
import com.example.hw5.entity.ChatMessageEntity;
import com.example.hw5.entity.ContactEntity;
import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ServiceException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.repository.ChatMessageRepository;
import com.example.hw5.repository.ChatRepository;
import com.example.hw5.repository.ContactRepository;
import org.springframework.dao.DataAccessException;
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
        try {
            ChatEntity chat = chatRepository.findByIdWithParticipants(chatId)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + chatId + " не найден"));
            ContactEntity author = contactRepository.findById(authorId)
                    .orElseThrow(() -> new NotFoundException("Контакт с id=" + authorId + " не найден"));
            chat.getParticipants().add(author);
            ChatMessageEntity entity = new ChatMessageEntity();
            entity.setChat(chat);
            entity.setAuthor(author);
            entity.setContent(content.trim());
            entity.setCreatedAt(LocalDateTime.now());
            ChatMessageEntity saved = chatMessageRepository.save(entity);
            return getById(saved.getId());
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при создании сообщения", e);
        }
    }

    @Transactional(readOnly = true)
    public ChatMessage getById(Long id) {
        validateId(id, "ID сообщения");
        try {
            ChatMessageEntity entity = chatMessageRepository.findByIdWithChatAndAuthor(id)
                    .orElseThrow(() -> new NotFoundException("Сообщение с id=" + id + " не найдено"));
            return toDomain(entity);
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при получении сообщения", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getByChatId(Long chatId) {
        validateId(chatId, "ID чата");
        if (!chatRepository.existsById(chatId)) {
            throw new NotFoundException("Чат с id=" + chatId + " не найден");
        }
        try {
            return chatMessageRepository.findAllByChatIdOrderByCreatedAt(chatId).stream()
                    .map(this::toDomain)
                    .toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при получении сообщений чата", e);
        }
    }

    @Transactional
    public ChatMessage update(Long id, String content) {
        validateId(id, "ID сообщения");
        validateText(content, "Текст сообщения");
        try {
            ChatMessageEntity entity = chatMessageRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Сообщение с id=" + id + " не найдено"));
            entity.setContent(content.trim());
            chatMessageRepository.save(entity);
            return getById(id);
        } catch (DataAccessException e) {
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
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при удалении сообщения", e);
        }
    }

    private ChatMessage toDomain(ChatMessageEntity entity) {
        return new ChatMessage(
                entity.getId(),
                entity.getChat().getId(),
                entity.getAuthor().getId(),
                entity.getAuthor().getName(),
                entity.getContent(),
                entity.getCreatedAt()
        );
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
