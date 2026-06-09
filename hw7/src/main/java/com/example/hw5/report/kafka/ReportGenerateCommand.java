package com.example.hw5.report.kafka;

import java.time.LocalDate;

public record ReportGenerateCommand(String requestId,
                                    LocalDate periodStart,
                                    LocalDate periodEnd,
                                    int attempt) {
}
