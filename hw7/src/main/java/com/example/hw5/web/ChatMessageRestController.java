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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class ChatMessageRestController {

    private final ChatMessageService chatMessageService;

    public ChatMessageRestController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @GetMapping("/chats/{chatId}/messages")
    public Flux<ChatMessageDto> listByChat(@PathVariable Long chatId) {
        return chatMessageService.getByChatId(chatId).map(ApiMapper::toDto);
    }

    @GetMapping("/messages/{id}")
    public Mono<ChatMessageDto> getById(@PathVariable Long id) {
        return chatMessageService.getById(id).map(ApiMapper::toDto);
    }

    @PostMapping("/chats/{chatId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChatMessageDto> create(@PathVariable Long chatId, @RequestBody ChatMessageCreateRequest request) {
        return chatMessageService.create(chatId, request.authorId(), request.content()).map(ApiMapper::toDto);
    }

    @PutMapping("/messages/{id}")
    public Mono<ChatMessageDto> update(@PathVariable Long id, @RequestBody ChatMessageUpdateRequest request) {
        return chatMessageService.update(id, request.content()).map(ApiMapper::toDto);
    }

    @DeleteMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return chatMessageService.delete(id);
    }
}
