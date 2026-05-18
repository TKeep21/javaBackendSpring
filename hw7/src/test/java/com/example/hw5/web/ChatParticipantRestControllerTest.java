package com.example.hw5.web;

import com.example.hw5.domain.Contact;
import com.example.hw5.service.ChatParticipantService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatParticipantRestController.class)
@Import(RestExceptionHandler.class)
class ChatParticipantRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatParticipantService participantService;

    @Test
    void listReturnsParticipants() throws Exception {
        when(participantService.listParticipants(1L))
                .thenReturn(List.of(new Contact(2L, "Bob", "bob@example.com", "+2")));

        mockMvc.perform(get("/api/chats/1/participants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bob"));
    }

    @Test
    void addReturnsNoContent() throws Exception {
        mockMvc.perform(post("/api/chats/1/participants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Request(2L))))
                .andExpect(status().isNoContent());

        verify(participantService).addParticipant(1L, 2L);
    }

    @Test
    void removeReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/chats/1/participants/2"))
                .andExpect(status().isNoContent());

        verify(participantService).removeParticipant(ArgumentMatchers.eq(1L), ArgumentMatchers.eq(2L));
    }

    private record Request(Long contactId) {
    }
}
