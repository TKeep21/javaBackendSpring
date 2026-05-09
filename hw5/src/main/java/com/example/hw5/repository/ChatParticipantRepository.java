package com.example.hw5.repository;

import com.example.hw5.domain.Contact;

import java.util.List;

public interface ChatParticipantRepository {

    boolean exists(Long chatId, Long contactId);

    int add(Long chatId, Long contactId);

    int remove(Long chatId, Long contactId);

    int removeByChatId(Long chatId);

    List<Contact> findParticipantsByChatId(Long chatId);
}
