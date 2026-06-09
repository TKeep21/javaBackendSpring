package com.example.hw5.report.service;

import reactor.core.publisher.Mono;

public interface ReportEventPublisher {

    ReportEventPublisher NOOP = (eventType, aggregateType, aggregateId, payload) -> Mono.empty();

    Mono<Void> publish(String eventType, String aggregateType, Long aggregateId, Object payload);
}
