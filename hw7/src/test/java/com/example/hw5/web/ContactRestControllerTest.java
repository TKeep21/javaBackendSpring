package com.example.hw5.web;

import com.example.hw5.domain.Contact;
import com.example.hw5.service.ContactService;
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

@WebMvcTest(ContactRestController.class)
@Import(RestExceptionHandler.class)
class ContactRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ContactService contactService;

    @Test
    void getAllReturnsContacts() throws Exception {
        when(contactService.getAll()).thenReturn(List.of(new Contact(1L, "Alice", "alice@example.com", "+1")));

        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("alice@example.com"));
    }

    @Test
    void getByIdReturnsContact() throws Exception {
        when(contactService.getById(3L)).thenReturn(new Contact(3L, "Bob", "bob@example.com", "+2"));

        mockMvc.perform(get("/api/contacts/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob"));
    }

    @Test
    void createReturnsCreated() throws Exception {
        when(contactService.create("Kate", "kate@example.com", "+3"))
                .thenReturn(new Contact(7L, "Kate", "kate@example.com", "+3"));

        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Request("Kate", "kate@example.com", "+3"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void updateReturnsUpdated() throws Exception {
        when(contactService.update(7L, "Kate2", "kate2@example.com", "+4"))
                .thenReturn(new Contact(7L, "Kate2", "kate2@example.com", "+4"));

        mockMvc.perform(put("/api/contacts/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Request("Kate2", "kate2@example.com", "+4"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("+4"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/contacts/4"))
                .andExpect(status().isNoContent());

        verify(contactService).delete(ArgumentMatchers.eq(4L));
    }

    private record Request(String name, String email, String phone) {
    }
}
