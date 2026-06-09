package com.example.hw5.report.service;

import com.example.hw5.report.config.ReportProperties;
import com.example.hw5.report.kafka.ReportDeleteCommand;
import com.example.hw5.report.kafka.ReportGenerateCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ReportCommandPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReportCommandPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ReportProperties reportProperties;

    public ReportCommandPublisher(KafkaTemplate<String, Object> kafkaTemplate, ReportProperties reportProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.reportProperties = reportProperties;
    }

    public Mono<Void> sendGenerate(ReportGenerateCommand command) {
        return Mono.fromFuture(kafkaTemplate.send(
                        reportProperties.getKafka().getGenerateTopic(),
                        command.periodStart() + ":" + command.periodEnd(),
                        command
                ))
                .doOnSuccess(result -> log.info(
                        "Report generation command was sent to Kafka: requestId={}, period={}..{}, attempt={}",
                        command.requestId(), command.periodStart(), command.periodEnd(), command.attempt()))
                .then();
    }

    public Mono<Void> sendDelete(ReportDeleteCommand command) {
        return Mono.fromFuture(kafkaTemplate.send(
                        reportProperties.getKafka().getDeleteTopic(),
                        String.valueOf(command.reportId()),
                        command
                ))
                .doOnSuccess(result -> log.info("Report delete command was sent to Kafka: reportId={}", command.reportId()))
                .then();
    }
}
