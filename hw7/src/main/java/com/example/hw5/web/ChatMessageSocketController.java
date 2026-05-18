package com.example.hw5.web;

import com.example.hw5.service.ChatMessageService;
import com.example.hw5.web.dto.ChatMessageCreateRequest;
import com.example.hw5.web.dto.ChatMessageDto;
import com.example.hw5.web.mapper.ApiMapper;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatMessageSocketController {

    private final ChatMessageService chatMessageService;

    public ChatMessageSocketController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @MessageMapping("/chats/{chatId}/messages")
    @SendTo("/topic/chats/{chatId}/messages")
    public ChatMessageDto send(@DestinationVariable Long chatId, ChatMessageCreateRequest request) {
        return ApiMapper.toDto(chatMessageService.create(chatId, request.authorId(), request.content()));
    }
}
