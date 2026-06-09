package com.example.hw5.report.kafka;

import com.example.hw5.report.config.ReportProperties;
import com.example.hw5.report.domain.ReportStatus;
import com.example.hw5.report.service.ReportCommandPublisher;
import com.example.hw5.report.service.ReportProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ReportKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(ReportKafkaListener.class);

    private final ReportProcessingService processingService;
    private final ReportCommandPublisher commandPublisher;
    private final ReportProperties reportProperties;

    public ReportKafkaListener(ReportProcessingService processingService,
                               ReportCommandPublisher commandPublisher,
                               ReportProperties reportProperties) {
        this.processingService = processingService;
        this.commandPublisher = commandPublisher;
        this.reportProperties = reportProperties;
    }

    @KafkaListener(topics = "${app.reports.kafka.events-topic}")
    public void onReportEvent(ReportEventMessage message, Acknowledgment acknowledgment) {
        log.info("Report event message was received: eventId={}, type={}", message.eventId(), message.eventType());
        processingService.saveEvent(message)
                .doOnError(error -> log.error("Report event processing failed: eventId={}", message.eventId(), error))
                .doFinally(signal -> acknowledgment.acknowledge())
                .subscribe();
    }

    @KafkaListener(topics = "${app.reports.kafka.generate-topic}")
    public void onGenerateReport(ReportGenerateCommand command, Acknowledgment acknowledgment) {
        log.info("Report generation message was received: requestId={}, period={}..{}, attempt={}",
                command.requestId(), command.periodStart(), command.periodEnd(), command.attempt());
        processingService.generateReport(command)
                .onErrorResume(error -> handleGenerationError(command, error))
                .doFinally(signal -> acknowledgment.acknowledge())
                .subscribe();
    }

    @KafkaListener(topics = "${app.reports.kafka.delete-topic}")
    public void onDeleteReport(ReportDeleteCommand command, Acknowledgment acknowledgment) {
        log.info("Report delete message was received: reportId={}", command.reportId());
        processingService.deleteReport(command)
                .doOnError(error -> log.error("Report delete processing failed: reportId={}", command.reportId(), error))
                .doFinally(signal -> acknowledgment.acknowledge())
                .subscribe();
    }

    private Mono<Void> handleGenerationError(ReportGenerateCommand command, Throwable error) {
        boolean canRetry = command.attempt() < reportProperties.getMaxAttempts();
        ReportStatus status = canRetry ? ReportStatus.FORMATION_ERROR : ReportStatus.NOT_FORMED;
        return processingService.markFailed(command, status, error)
                .then(canRetry ? scheduleRetry(command) : Mono.empty());
    }

    private Mono<Void> scheduleRetry(ReportGenerateCommand command) {
        ReportGenerateCommand retryCommand = new ReportGenerateCommand(
                command.requestId(),
                command.periodStart(),
                command.periodEnd(),
                command.attempt() + 1
        );
        return Mono.fromRunnable(() -> Mono.delay(reportProperties.getRetryDelay())
                .then(commandPublisher.sendGenerate(retryCommand))
                .doOnSubscribe(subscription -> log.info(
                        "Report retry was scheduled: requestId={}, nextAttempt={}, delay={}",
                        retryCommand.requestId(), retryCommand.attempt(), reportProperties.getRetryDelay()))
                .doOnError(error -> log.error("Report retry scheduling failed: requestId={}", retryCommand.requestId(), error))
                .subscribe());
    }
}
