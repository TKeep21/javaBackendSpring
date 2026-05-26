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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chats")
public class ChatRestController {

    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public Flux<ChatDto> getAll() {
        return chatService.getAll().map(ApiMapper::toDto);
    }

    @GetMapping("/{id}")
    public Mono<ChatDto> getById(@PathVariable Long id) {
        return chatService.getById(id).map(ApiMapper::toDto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChatDto> create(@RequestBody ChatUpsertRequest request) {
        return chatService.create(request.title(), request.description(), request.ownerId()).map(ApiMapper::toDto);
    }

    @PutMapping("/{id}")
    public Mono<ChatDto> update(@PathVariable Long id, @RequestBody ChatUpsertRequest request) {
        return chatService.update(id, request.title(), request.description(), request.ownerId()).map(ApiMapper::toDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return chatService.delete(id);
    }
}
