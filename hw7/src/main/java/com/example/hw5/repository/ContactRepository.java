package com.example.hw5.repository;

import com.example.hw5.entity.ContactEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ContactRepository extends ReactiveCrudRepository<ContactEntity, Long> {

    Flux<ContactEntity> findAllByOrderByIdAsc();

    Mono<ContactEntity> findByUserId(Long userId);
}
