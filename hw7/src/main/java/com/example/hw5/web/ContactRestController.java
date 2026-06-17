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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/contacts")
public class ContactRestController {

    private final ContactService contactService;

    public ContactRestController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public Flux<ContactDto> getAll() {
        return contactService.getAll().map(ApiMapper::toDto);
    }

    @GetMapping("/{id}")
    public Mono<ContactDto> getById(@PathVariable Long id) {
        return contactService.getById(id).map(ApiMapper::toDto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ContactDto> create(@RequestBody ContactUpsertRequest request) {
        return contactService.create(
                request.name(),
                request.email(),
                request.phone(),
                request.username(),
                request.password(),
                request.roles()
        ).map(ApiMapper::toDto);
    }

    @PutMapping("/{id}")
    public Mono<ContactDto> update(@PathVariable Long id, @RequestBody ContactUpsertRequest request) {
        return contactService.update(
                id,
                request.name(),
                request.email(),
                request.phone(),
                request.username(),
                request.password(),
                request.roles()
        ).map(ApiMapper::toDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return contactService.delete(id);
    }
}
