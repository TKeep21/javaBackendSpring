package com.example.hw5.domain;

import java.time.LocalDateTime;

public record ChatMessage(Long id,
                          Long chatId,
                          Long authorId,
                          String authorName,
                          String content,
                          LocalDateTime createdAt) {
}
