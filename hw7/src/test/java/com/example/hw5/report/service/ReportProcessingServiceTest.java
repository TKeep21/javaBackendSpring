package com.example.hw5.report.service;

import com.example.hw5.report.config.ReportProperties;
import com.example.hw5.report.domain.ReportStatus;
import com.example.hw5.report.kafka.ReportEventMessage;
import com.example.hw5.report.kafka.ReportGenerateCommand;
import com.example.hw5.report.repository.ReportRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.context.annotation.Import;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataR2dbcTest(properties = {
        "spring.sql.init.mode=always",
        "spring.r2dbc.url=r2dbc:h2:mem:///report-processing-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "app.reports.generation-delay=10ms"
})
@Import({ReportProcessingService.class, ReportProcessingServiceTest.ReportTestConfig.class})
class ReportProcessingServiceTest {

    @Autowired
    private ReportProcessingService processingService;

    @Autowired
    private ReportRepository reportRepository;

    @Test
    void generatesReportFromSavedEvents() {
        LocalDate day = LocalDate.of(2026, 6, 9);
        ReportEventMessage event = new ReportEventMessage(
                UUID.randomUUID().toString(),
                "MESSAGE_CREATED",
                "MESSAGE",
                42L,
                1L,
                "alice",
                "{\"content\":\"hello\"}",
                LocalDateTime.of(2026, 6, 9, 12, 0)
        );
        ReportGenerateCommand command = new ReportGenerateCommand(UUID.randomUUID().toString(), day, day, 1);

        StepVerifier.create(processingService.saveEvent(event).then(processingService.generateReport(command)))
                .verifyComplete();

        StepVerifier.create(reportRepository.findByPeriodStartAndPeriodEnd(day, day))
                .assertNext(report -> {
                    assertThat(report.getStatus()).isEqualTo(ReportStatus.FORMED.getDisplayName());
                    assertThat(report.getRequestId()).isEqualTo(command.requestId());
                    assertThat(report.getBody()).contains("Всего событий: 1", "MESSAGE_CREATED", "alice#1");
                })
                .verifyComplete();
    }

    @Test
    void lastGenerationRequestWinsForSamePeriod() {
        LocalDate day = LocalDate.of(2026, 6, 9);
        ReportGenerateCommand first = new ReportGenerateCommand(UUID.randomUUID().toString(), day, day, 1);
        ReportGenerateCommand second = new ReportGenerateCommand(UUID.randomUUID().toString(), day, day, 1);

        Mono<Void> firstRun = processingService.generateReport(first).subscribeOn(Schedulers.parallel());
        Mono<Void> secondRun = Mono.delay(Duration.ofMillis(2)).then(processingService.generateReport(second));

        StepVerifier.create(Mono.when(firstRun, secondRun))
                .verifyComplete();

        StepVerifier.create(reportRepository.findByPeriodStartAndPeriodEnd(day, day))
                .assertNext(report -> {
                    assertThat(report.getStatus()).isEqualTo(ReportStatus.FORMED.getDisplayName());
                    assertThat(report.getRequestId()).isEqualTo(second.requestId());
                })
                .verifyComplete();
    }

    @EnableConfigurationProperties(ReportProperties.class)
    static class ReportTestConfig {
    }
}
