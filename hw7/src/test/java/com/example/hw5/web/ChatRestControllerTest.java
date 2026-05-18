package com.example.hw5.web;

import com.example.hw5.domain.ChatDetails;
import com.example.hw5.service.ChatService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatRestController.class)
@Import(RestExceptionHandler.class)
class ChatRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChatService chatService;

    @Test
    void getAllReturnsChats() throws Exception {
        when(chatService.getAll()).thenReturn(List.of(
                new ChatDetails(1L, "Backend", "Main", 10L, "Alice", 2)
        ));

        mockMvc.perform(get("/api/chats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].ownerName").value("Alice"));
    }

    @Test
    void getByIdReturnsChat() throws Exception {
        when(chatService.getById(1L)).thenReturn(new ChatDetails(1L, "Backend", "Main", 10L, "Alice", 2));

        mockMvc.perform(get("/api/chats/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Backend"));
    }

    @Test
    void createReturnsCreated() throws Exception {
        when(chatService.create("New", "Desc", 10L))
                .thenReturn(new ChatDetails(5L, "New", "Desc", 10L, "Alice", 0));

        mockMvc.perform(post("/api/chats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Request("New", "Desc", 10L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void updateReturnsUpdated() throws Exception {
        when(chatService.update(5L, "Renamed", "Desc2", 11L))
                .thenReturn(new ChatDetails(5L, "Renamed", "Desc2", 11L, "Bob", 1));

        mockMvc.perform(put("/api/chats/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Request("Renamed", "Desc2", 11L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(11));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/chats/3"))
                .andExpect(status().isNoContent());

        verify(chatService).delete(ArgumentMatchers.eq(3L));
    }

    private record Request(String title, String description, Long ownerId) {
    }
}
