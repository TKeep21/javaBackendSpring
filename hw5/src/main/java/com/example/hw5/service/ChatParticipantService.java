package com.example.hw5.service;

import com.example.hw5.domain.Contact;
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
public class ChatParticipantService {

    private final ChatParticipantRepository participantRepository;
    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;

    public ChatParticipantService(ChatParticipantRepository participantRepository,
                                  ChatRepository chatRepository,
                                  ContactRepository contactRepository) {
        this.participantRepository = participantRepository;
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public void addParticipant(Long chatId, Long contactId) {
        validateId(chatId, "ID чата");
        validateId(contactId, "ID контакта");
        ensureChatExists(chatId);
        ensureContactExists(contactId);
        if (participantRepository.exists(chatId, contactId)) {
            throw new ValidationException("Контакт уже является участником чата");
        }
        try {
            participantRepository.add(chatId, contactId);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при добавлении участника", e);
        }
    }

    @Transactional
    public void removeParticipant(Long chatId, Long contactId) {
        validateId(chatId, "ID чата");
        validateId(contactId, "ID контакта");
        ensureChatExists(chatId);
        ensureContactExists(contactId);
        try {
            boolean deleted = participantRepository.remove(chatId, contactId);
            if (!deleted) {
                throw new NotFoundException("Участник не найден в этом чате");
            }
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при удалении участника", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Contact> listParticipants(Long chatId) {
        validateId(chatId, "ID чата");
        ensureChatExists(chatId);
        try {
            return participantRepository.findParticipantsByChatId(chatId);
        } catch (RepositoryException e) {
            throw new ServiceException("Ошибка при получении участников чата", e);
        }
    }

    private void ensureChatExists(Long chatId) {
        if (!chatRepository.existsById(chatId)) {
            throw new NotFoundException("Чат с id=" + chatId + " не найден");
        }
    }

    private void ensureContactExists(Long contactId) {
        if (!contactRepository.existsById(contactId)) {
            throw new NotFoundException("Контакт с id=" + contactId + " не найден");
        }
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new ValidationException(fieldName + " должен быть положительным");
        }
    }
}
