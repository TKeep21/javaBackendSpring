package com.example.hw5.web;

import com.example.hw5.service.ContactService;
import com.example.hw5.web.dto.ContactDto;
import com.example.hw5.web.dto.ContactUpsertRequest;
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
@RequestMapping("/api/contacts")
public class ContactRestController {

    private final ContactService contactService;

    public ContactRestController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public List<ContactDto> getAll() {
        return contactService.getAll().stream().map(ApiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public ContactDto getById(@PathVariable Long id) {
        return ApiMapper.toDto(contactService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactDto create(@RequestBody ContactUpsertRequest request) {
        return ApiMapper.toDto(contactService.create(request.name(), request.email(), request.phone()));
    }

    @PutMapping("/{id}")
    public ContactDto update(@PathVariable Long id, @RequestBody ContactUpsertRequest request) {
        return ApiMapper.toDto(contactService.update(id, request.name(), request.email(), request.phone()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        contactService.delete(id);
    }
}
