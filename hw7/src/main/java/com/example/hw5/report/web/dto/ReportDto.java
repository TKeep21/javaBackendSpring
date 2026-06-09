package com.example.hw5.report.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportDto(Long id,
                        LocalDate periodStart,
                        LocalDate periodEnd,
                        String status,
                        String body,
                        String errorMessage,
                        LocalDateTime createdAt,
                        LocalDateTime updatedAt) {
}
