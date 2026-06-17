package com.example.hw5.report.service;

import com.example.hw5.exception.ValidationException;
import com.example.hw5.report.config.ReportProperties;
import com.example.hw5.report.domain.ReportStatus;
import com.example.hw5.report.entity.ReportEntity;
import com.example.hw5.report.entity.ReportEventEntity;
import com.example.hw5.report.kafka.ReportDeleteCommand;
import com.example.hw5.report.kafka.ReportEventMessage;
import com.example.hw5.report.kafka.ReportGenerateCommand;
import com.example.hw5.report.repository.ReportEventRepository;
import com.example.hw5.report.repository.ReportRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportProcessingService {

    private static final Logger log = LoggerFactory.getLogger(ReportProcessingService.class);

    private final ReportRepository reportRepository;
    private final ReportEventRepository eventRepository;
    private final DatabaseClient databaseClient;
    private final ReportProperties reportProperties;

    public ReportProcessingService(ReportRepository reportRepository,
                                   ReportEventRepository eventRepository,
                                   DatabaseClient databaseClient,
                                   ReportProperties reportProperties) {
        this.reportRepository = reportRepository;
        this.eventRepository = eventRepository;
        this.databaseClient = databaseClient;
        this.reportProperties = reportProperties;
    }

    @Transactional
    public Mono<Void> saveEvent(ReportEventMessage message) {
        return eventRepository.existsByEventId(message.eventId())
                .flatMap(exists -> {
                    if (exists) {
                        log.info("Report event was already saved: eventId={}", message.eventId());
                        return Mono.empty();
                    }
                    ReportEventEntity entity = new ReportEventEntity();
                    entity.setEventId(message.eventId());
                    entity.setEventType(message.eventType());
                    entity.setAggregateType(message.aggregateType());
                    entity.setAggregateId(message.aggregateId());
                    entity.setActorUserId(message.actorUserId());
                    entity.setActorUsername(message.actorUsername());
                    entity.setPayload(message.payload());
                    entity.setOccurredAt(message.occurredAt());
                    entity.setSavedAt(LocalDateTime.now());
                    return eventRepository.save(entity).then();
                })
                .doOnSuccess(ignored -> log.info("Report event was processed: eventId={}, type={}",
                        message.eventId(), message.eventType()));
    }

    public Mono<Void> generateReport(ReportGenerateCommand command) {
        validatePeriod(command.periodStart(), command.periodEnd());
        return saveForming(command)
                .doOnNext(report -> log.info(
                        "Report was saved in forming status: id={}, requestId={}, period={}..{}",
                        report.getId(), command.requestId(), command.periodStart(), command.periodEnd()))
                .then(Mono.delay(reportProperties.getGenerationDelay()))
                .then(aggregateBody(command.periodStart(), command.periodEnd()))
                .flatMap(body -> reportRepository.updateCurrentRequest(
                        command.periodStart(),
                        command.periodEnd(),
                        command.requestId(),
                        ReportStatus.FORMED.getDisplayName(),
                        body,
                        null,
                        LocalDateTime.now()
                ))
                .doOnNext(updated -> {
                    if (updated > 0) {
                        log.info("Report was formed: requestId={}, period={}..{}",
                                command.requestId(), command.periodStart(), command.periodEnd());
                    } else {
                        log.info("Report generation result is obsolete and was ignored: requestId={}, period={}..{}",
                                command.requestId(), command.periodStart(), command.periodEnd());
                    }
                })
                .then();
    }

    @Transactional
    public Mono<Void> markFailed(ReportGenerateCommand command, ReportStatus status, Throwable error) {
        String message = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
        return reportRepository.updateCurrentRequest(
                        command.periodStart(),
                        command.periodEnd(),
                        command.requestId(),
                        status.getDisplayName(),
                        null,
                        message,
                        LocalDateTime.now()
                )
                .doOnNext(updated -> {
                    if (updated > 0) {
                        log.warn("Report status was changed after generation error: requestId={}, status={}, attempt={}, error={}",
                                command.requestId(), status.getDisplayName(), command.attempt(), message);
                    } else {
                        log.info("Report failure status is obsolete and was ignored: requestId={}, status={}",
                                command.requestId(), status.getDisplayName());
                    }
                })
                .then();
    }

    @Transactional
    public Mono<Void> deleteReport(ReportDeleteCommand command) {
        return reportRepository.findById(command.reportId())
                .flatMap(report -> reportRepository.delete(report).thenReturn(true))
                .defaultIfEmpty(false)
                .doOnNext(deleted -> {
                    if (deleted) {
                        log.info("Report delete command was processed: reportId={}", command.reportId());
                    } else {
                        log.info("Report delete command ignored, report was not found: reportId={}", command.reportId());
                    }
                })
                .then();
    }

    private Mono<ReportEntity> saveForming(ReportGenerateCommand command) {
        LocalDateTime now = LocalDateTime.now();
        return databaseClient.sql("""
                        merge into reports (
                            period_start,
                            period_end,
                            status,
                            body,
                            error_message,
                            request_id,
                            created_at,
                            updated_at
                        )
                        key (period_start, period_end)
                        values (
                            :periodStart,
                            :periodEnd,
                            :status,
                            :body,
                            :errorMessage,
                            :requestId,
                            :createdAt,
                            :updatedAt
                        )
                        """)
                .bind("periodStart", command.periodStart())
                .bind("periodEnd", command.periodEnd())
                .bind("status", ReportStatus.FORMING.getDisplayName())
                .bindNull("body", String.class)
                .bindNull("errorMessage", String.class)
                .bind("requestId", command.requestId())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .fetch()
                .rowsUpdated()
                .then(reportRepository.findByPeriodStartAndPeriodEnd(command.periodStart(), command.periodEnd()));
    }

    private Mono<String> aggregateBody(LocalDate periodStart, LocalDate periodEnd) {
        LocalDateTime start = periodStart.atStartOfDay();
        LocalDateTime end = periodEnd.atTime(LocalTime.MAX);
        return eventRepository.findAllByOccurredAtBetweenOrderByOccurredAtAsc(start, end)
                .collectList()
                .map(events -> buildBody(periodStart, periodEnd, events));
    }

    private String buildBody(LocalDate periodStart, LocalDate periodEnd, List<ReportEventEntity> events) {
        Map<String, Long> byType = new LinkedHashMap<>();
        Map<String, Long> byAggregate = new LinkedHashMap<>();
        Map<String, Long> byActor = new LinkedHashMap<>();
        for (ReportEventEntity event : events) {
            byType.merge(event.getEventType(), 1L, Long::sum);
            byAggregate.merge(event.getAggregateType(), 1L, Long::sum);
            byActor.merge(actorLabel(event), 1L, Long::sum);
        }

        StringBuilder builder = new StringBuilder();
        builder.append("Отчет за период ").append(periodStart).append(" - ").append(periodEnd).append('\n');
        builder.append("Всего событий: ").append(events.size()).append('\n');
        builder.append('\n').append("События по типам:").append('\n');
        appendCounters(builder, byType);
        builder.append('\n').append("События по сущностям:").append('\n');
        appendCounters(builder, byAggregate);
        builder.append('\n').append("События по пользователям:").append('\n');
        appendCounters(builder, byActor);
        builder.append('\n').append("Детализация:").append('\n');
        for (ReportEventEntity event : events) {
            builder.append("- ")
                    .append(event.getOccurredAt())
                    .append(" | ")
                    .append(event.getEventType())
                    .append(" | ")
                    .append(event.getAggregateType())
                    .append("#")
                    .append(event.getAggregateId() == null ? "-" : event.getAggregateId())
                    .append(" | actor=")
                    .append(actorLabel(event))
                    .append(" | ")
                    .append(event.getPayload())
                    .append('\n');
        }
        return builder.toString();
    }

    private void appendCounters(StringBuilder builder, Map<String, Long> counters) {
        if (counters.isEmpty()) {
            builder.append("- Нет событий").append('\n');
            return;
        }
        for (Map.Entry<String, Long> entry : counters.entrySet()) {
            builder.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
        }
    }

    private String actorLabel(ReportEventEntity event) {
        if (event.getActorUsername() == null || event.getActorUsername().isBlank()) {
            return "unknown";
        }
        if (event.getActorUserId() == null) {
            return event.getActorUsername();
        }
        return event.getActorUsername() + "#" + event.getActorUserId();
    }

    private void validatePeriod(LocalDate periodStart, LocalDate periodEnd) {
        if (periodStart == null || periodEnd == null) {
            throw new ValidationException("Период отчета обязателен");
        }
        if (periodEnd.isBefore(periodStart)) {
            throw new ValidationException("Дата окончания периода не должна быть раньше даты начала");
        }
    }
}
