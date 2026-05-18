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

import java.util.List;

@RestController
@RequestMapping("/api/chats/{chatId}/participants")
public class ChatParticipantRestController {

    private final ChatParticipantService participantService;

    public ChatParticipantRestController(ChatParticipantService participantService) {
        this.participantService = participantService;
    }

    @GetMapping
    public List<ContactDto> list(@PathVariable Long chatId) {
        return participantService.listParticipants(chatId).stream().map(ApiMapper::toDto).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(@PathVariable Long chatId, @RequestBody ChatParticipantAddRequest request) {
        participantService.addParticipant(chatId, request.contactId());
    }

    @DeleteMapping("/{contactId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long chatId, @PathVariable Long contactId) {
        participantService.removeParticipant(chatId, contactId);
    }
}
