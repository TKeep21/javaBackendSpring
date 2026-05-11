package com.example.hw5.service;

import com.example.hw5.domain.Contact;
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
public class ChatParticipantService {

    private final ChatRepository chatRepository;
    private final ContactRepository contactRepository;

    public ChatParticipantService(ChatRepository chatRepository,
                                  ContactRepository contactRepository) {
        this.chatRepository = chatRepository;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public void addParticipant(Long chatId, Long contactId) {
        validateId(chatId, "ID чата");
        validateId(contactId, "ID контакта");
        try {
            ChatEntity chat = chatRepository.findByIdWithParticipants(chatId)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + chatId + " не найден"));
            ContactEntity contact = contactRepository.findById(contactId)
                    .orElseThrow(() -> new NotFoundException("Контакт с id=" + contactId + " не найден"));
            if (chatRepository.countParticipantInChat(chatId, contactId) > 0) {
                throw new ValidationException("Контакт уже является участником чата");
            }
            chat.getParticipants().add(contact);
            chatRepository.save(chat);
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при добавлении участника", e);
        }
    }

    @Transactional
    public void removeParticipant(Long chatId, Long contactId) {
        validateId(chatId, "ID чата");
        validateId(contactId, "ID контакта");
        try {
            ChatEntity chat = chatRepository.findByIdWithParticipants(chatId)
                    .orElseThrow(() -> new NotFoundException("Чат с id=" + chatId + " не найден"));
            if (!contactRepository.existsById(contactId)) {
                throw new NotFoundException("Контакт с id=" + contactId + " не найден");
            }
            boolean removed = chat.getParticipants().removeIf(contact -> contact.getId().equals(contactId));
            if (!removed) {
                throw new NotFoundException("Участник не найден в этом чате");
            }
            chatRepository.save(chat);
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при удалении участника", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Contact> listParticipants(Long chatId) {
        validateId(chatId, "ID чата");
        if (!chatRepository.existsById(chatId)) {
            throw new NotFoundException("Чат с id=" + chatId + " не найден");
        }
        try {
            return chatRepository.findParticipantContacts(chatId);
        } catch (DataAccessException e) {
            throw new ServiceException("Ошибка при получении участников чата", e);
        }
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new ValidationException(fieldName + " должен быть положительным");
        }
    }
}
