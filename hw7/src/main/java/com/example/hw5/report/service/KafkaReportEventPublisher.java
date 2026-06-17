package com.example.hw5.report.service;

import com.example.hw5.report.config.ReportProperties;
import com.example.hw5.report.kafka.ReportEventMessage;
import com.example.hw5.security.CurrentUserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class KafkaReportEventPublisher implements ReportEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaReportEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final ReportProperties reportProperties;
    private final CurrentUserService currentUserService;

    public KafkaReportEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                     ObjectMapper objectMapper,
                                     ReportProperties reportProperties,
                                     CurrentUserService currentUserService) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.reportProperties = reportProperties;
        this.currentUserService = currentUserService;
    }

    @Override
    public Mono<Void> publish(String eventType, String aggregateType, Long aggregateId, Object payload) {
        return currentUserService.currentUser()
                .map(user -> new Actor(user.id(), user.username()))
                .onErrorReturn(AccessDeniedException.class, new Actor(null, "system"))
                .flatMap(actor -> Mono.fromCallable(() -> new ReportEventMessage(
                                UUID.randomUUID().toString(),
                                eventType,
                                aggregateType,
                                aggregateId,
                                actor.userId(),
                                actor.username(),
                                serialize(payload),
                                LocalDateTime.now()
                        )))
                .flatMap(message -> Mono.fromFuture(kafkaTemplate.send(
                        reportProperties.getKafka().getEventsTopic(),
                        message.aggregateType() + ":" + message.aggregateId(),
                        message
                )))
                .doOnSuccess(result -> log.info("Report event was sent to Kafka: type={}, aggregateType={}, aggregateId={}",
                        eventType, aggregateType, aggregateId))
                .then();
    }

    private String serialize(Object payload) throws JsonProcessingException {
        return objectMapper.writeValueAsString(payload);
    }

    private record Actor(Long userId, String username) {
    }
}
