package com.example.hw5.web;

import com.example.hw5.service.ChatMessageService;
import com.example.hw5.web.dto.ChatMessageCreateRequest;
import com.example.hw5.web.dto.ChatMessageDto;
import com.example.hw5.web.dto.ChatMessageUpdateRequest;
import com.example.hw5.web.mapper.ApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatMessageRestController {

    private final ChatMessageService chatMessageService;

    public ChatMessageRestController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @GetMapping("/chats/{chatId}/messages")
    public List<ChatMessageDto> listByChat(@PathVariable Long chatId) {
        return chatMessageService.getByChatId(chatId).stream().map(ApiMapper::toDto).toList();
    }

    @GetMapping("/messages/{id}")
    public ChatMessageDto getById(@PathVariable Long id) {
        return ApiMapper.toDto(chatMessageService.getById(id));
    }

    @PostMapping("/chats/{chatId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessageDto create(@PathVariable Long chatId, @RequestBody ChatMessageCreateRequest request) {
        return ApiMapper.toDto(chatMessageService.create(chatId, request.authorId(), request.content()));
    }

    @PutMapping("/messages/{id}")
    public ChatMessageDto update(@PathVariable Long id, @RequestBody ChatMessageUpdateRequest request) {
        return ApiMapper.toDto(chatMessageService.update(id, request.content()));
    }

    @DeleteMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        chatMessageService.delete(id);
    }
}
