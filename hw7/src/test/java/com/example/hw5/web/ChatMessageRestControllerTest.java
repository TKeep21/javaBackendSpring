package com.example.hw5.web;

import com.example.hw5.domain.ChatMessage;
import com.example.hw5.service.ChatMessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatMessageRestController.class)
@Import(RestExceptionHandler.class)
class ChatMessageRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatMessageService chatMessageService;

    @Test
    void listByChatReturnsMessages() throws Exception {
        when(chatMessageService.getByChatId(1L)).thenReturn(List.of(message(9L, "Hi")));

        mockMvc.perform(get("/api/chats/1/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9))
                .andExpect(jsonPath("$[0].content").value("Hi"));
    }

    @Test
    void getByIdReturnsMessage() throws Exception {
        when(chatMessageService.getById(9L)).thenReturn(message(9L, "Hi"));

        mockMvc.perform(get("/api/messages/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorName").value("Alice"));
    }

    @Test
    void createReturnsCreated() throws Exception {
        when(chatMessageService.create(1L, 2L, "Hello")).thenReturn(message(11L, "Hello"));

        mockMvc.perform(post("/api/chats/1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateRequest(2L, "Hello"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11));
    }

    @Test
    void updateReturnsMessage() throws Exception {
        when(chatMessageService.update(11L, "Edited")).thenReturn(message(11L, "Edited"));

        mockMvc.perform(put("/api/messages/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateRequest("Edited"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Edited"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/messages/11"))
                .andExpect(status().isNoContent());

        verify(chatMessageService).delete(ArgumentMatchers.eq(11L));
    }

    private ChatMessage message(Long id, String content) {
        return new ChatMessage(id, 1L, 2L, "Alice", content, LocalDateTime.of(2026, 5, 18, 10, 0));
    }

    private record CreateRequest(Long authorId, String content) {
    }

    private record UpdateRequest(String content) {
    }
}
