package com.example.hw5.report.web.dto;

import java.time.LocalDate;

public record ReportGenerateRequest(LocalDate periodStart,
                                    LocalDate periodEnd) {
}
