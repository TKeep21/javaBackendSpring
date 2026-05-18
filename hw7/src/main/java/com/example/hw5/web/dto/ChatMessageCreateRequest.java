package com.example.hw5.web.dto;

public record ChatMessageCreateRequest(Long authorId,
                                       String content) {
}
