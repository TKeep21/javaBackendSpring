package com.example.hw5.report.service;

import com.example.hw5.exception.ValidationException;
import com.example.hw5.report.entity.ReportEntity;
import com.example.hw5.report.kafka.ReportDeleteCommand;
import com.example.hw5.report.kafka.ReportGenerateCommand;
import com.example.hw5.report.repository.ReportRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final ReportCommandPublisher commandPublisher;

    public ReportService(ReportRepository reportRepository, ReportCommandPublisher commandPublisher) {
        this.reportRepository = reportRepository;
        this.commandPublisher = commandPublisher;
    }

    public Flux<ReportEntity> getAll() {
        return reportRepository.findAllByOrderByPeriodStartDescPeriodEndDesc();
    }

    public Mono<Void> requestGeneration(LocalDate periodStart, LocalDate periodEnd) {
        validatePeriod(periodStart, periodEnd);
        ReportGenerateCommand command = new ReportGenerateCommand(
                UUID.randomUUID().toString(),
                periodStart,
                periodEnd,
                1
        );
        return commandPublisher.sendGenerate(command);
    }

    public Mono<Void> requestDelete(Long reportId) {
        if (reportId == null || reportId <= 0) {
            return Mono.error(new ValidationException("ID отчета должен быть положительным"));
        }
        return commandPublisher.sendDelete(new ReportDeleteCommand(reportId));
    }

    private void validatePeriod(LocalDate periodStart, LocalDate periodEnd) {
        if (periodStart == null) {
            throw new ValidationException("Дата начала периода обязательна");
        }
        if (periodEnd == null) {
            throw new ValidationException("Дата окончания периода обязательна");
        }
        if (periodEnd.isBefore(periodStart)) {
            throw new ValidationException("Дата окончания периода не должна быть раньше даты начала");
        }
    }
}
