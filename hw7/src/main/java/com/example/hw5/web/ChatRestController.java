package com.example.hw5.web;

import com.example.hw5.service.ChatService;
import com.example.hw5.web.dto.ChatDto;
import com.example.hw5.web.dto.ChatUpsertRequest;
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
@RequestMapping("/api/chats")
public class ChatRestController {

    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public List<ChatDto> getAll() {
        return chatService.getAll().stream().map(ApiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public ChatDto getById(@PathVariable Long id) {
        return ApiMapper.toDto(chatService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatDto create(@RequestBody ChatUpsertRequest request) {
        return ApiMapper.toDto(chatService.create(request.title(), request.description(), request.ownerId()));
    }

    @PutMapping("/{id}")
    public ChatDto update(@PathVariable Long id, @RequestBody ChatUpsertRequest request) {
        return ApiMapper.toDto(chatService.update(id, request.title(), request.description(), request.ownerId()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        chatService.delete(id);
    }
}
