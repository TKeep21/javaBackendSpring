package com.example.hw5.web.mapper;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.domain.ChatMessage;
import com.example.hw5.domain.Contact;
import com.example.hw5.web.dto.ChatDto;
import com.example.hw5.web.dto.ChatMessageDto;
import com.example.hw5.web.dto.ContactDto;

public final class ApiMapper {

    private ApiMapper() {
    }

    public static ChatDto toDto(ChatDetails chatDetails) {
        return new ChatDto(
                chatDetails.id(),
                chatDetails.title(),
                chatDetails.description(),
                chatDetails.ownerId(),
                chatDetails.ownerName(),
                chatDetails.participantsCount()
        );
    }

    public static ContactDto toDto(Contact contact) {
        return new ContactDto(
                contact.id(),
                contact.name(),
                contact.email(),
                contact.phone(),
                contact.userId(),
                contact.username(),
                contact.roles()
        );
    }

    public static ChatMessageDto toDto(ChatMessage message) {
        return new ChatMessageDto(
                message.id(),
                message.chatId(),
                message.authorId(),
                message.authorName(),
                message.content(),
                message.createdAt()
        );
    }
}
