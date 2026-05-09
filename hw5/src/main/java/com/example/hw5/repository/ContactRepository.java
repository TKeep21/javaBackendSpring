package com.example.hw5.repository;

import com.example.hw5.domain.Contact;

import java.util.List;
import java.util.Optional;

public interface ContactRepository {

    Contact create(Contact contact);

    Optional<Contact> findById(Long id);

    List<Contact> findAll();

    int update(Contact contact);

    int deleteById(Long id);

    boolean existsById(Long id);
}
