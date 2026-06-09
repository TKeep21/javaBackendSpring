package com.example.hw5.report.repository;

import com.example.hw5.report.entity.ReportEventEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface ReportEventRepository extends ReactiveCrudRepository<ReportEventEntity, Long> {

    Mono<Boolean> existsByEventId(String eventId);

    Flux<ReportEventEntity> findAllByOccurredAtBetweenOrderByOccurredAtAsc(LocalDateTime start, LocalDateTime end);
}
