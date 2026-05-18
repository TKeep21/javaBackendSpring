package com.example.hw5.web.dto;

import java.time.LocalDateTime;

public record ApiErrorDto(LocalDateTime timestamp,
                          int status,
                          String error,
                          String message,
                          String path) {
}
