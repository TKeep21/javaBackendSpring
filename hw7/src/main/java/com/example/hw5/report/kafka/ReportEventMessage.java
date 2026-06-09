package com.example.hw5.report.kafka;

import java.time.LocalDateTime;

public record ReportEventMessage(String eventId,
                                 String eventType,
                                 String aggregateType,
                                 Long aggregateId,
                                 String payload,
                                 LocalDateTime occurredAt) {
}
