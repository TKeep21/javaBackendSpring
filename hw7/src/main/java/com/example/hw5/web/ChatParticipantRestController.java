package com.example.hw5.web;

import com.example.hw5.service.ChatParticipantService;
import com.example.hw5.web.dto.ChatParticipantAddRequest;
import com.example.hw5.web.dto.ContactDto;
import com.example.hw5.web.mapper.ApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chats/{chatId}/participants")
public class ChatParticipantRestController {

    private final ChatParticipantService participantService;

    public ChatParticipantRestController(ChatParticipantService participantService) {
        this.participantService = participantService;
    }

    @GetMapping
    public Flux<ContactDto> list(@PathVariable Long chatId) {
        return participantService.listParticipants(chatId).map(ApiMapper::toDto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> add(@PathVariable Long chatId, @RequestBody ChatParticipantAddRequest request) {
        return participantService.addParticipant(chatId, request.contactId());
    }

    @DeleteMapping("/{contactId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> remove(@PathVariable Long chatId, @PathVariable Long contactId) {
        return participantService.removeParticipant(chatId, contactId);
    }
}
