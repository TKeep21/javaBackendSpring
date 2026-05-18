package com.example.hw5.web.dto;

import java.time.LocalDateTime;

public record ChatMessageDto(Long id,
                             Long chatId,
                             Long authorId,
                             String authorName,
                             String content,
                             LocalDateTime createdAt) {
}
