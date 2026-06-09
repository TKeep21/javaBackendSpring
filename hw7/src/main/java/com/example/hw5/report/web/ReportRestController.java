package com.example.hw5.report.web;

import com.example.hw5.report.entity.ReportEntity;
import com.example.hw5.report.service.ReportService;
import com.example.hw5.report.web.dto.ReportDto;
import com.example.hw5.report.web.dto.ReportGenerateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/reports")
public class ReportRestController {

    private final ReportService reportService;

    public ReportRestController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public Flux<ReportDto> getAll() {
        return reportService.getAll().map(this::toDto);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Void> generate(@RequestBody ReportGenerateRequest request) {
        return reportService.requestGeneration(request.periodStart(), request.periodEnd());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Void> delete(@PathVariable Long id) {
        return reportService.requestDelete(id);
    }

    private ReportDto toDto(ReportEntity entity) {
        return new ReportDto(
                entity.getId(),
                entity.getPeriodStart(),
                entity.getPeriodEnd(),
                entity.getStatus(),
                entity.getBody(),
                entity.getErrorMessage(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
