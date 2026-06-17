package com.example.hw5.web;

import com.example.hw5.exception.NotFoundException;
import com.example.hw5.exception.ValidationException;
import com.example.hw5.web.dto.ApiErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Mono<ApiErrorDto> handleNotFound(NotFoundException ex, ServerWebExchange exchange) {
        return Mono.just(toError(HttpStatus.NOT_FOUND, ex.getMessage(), exchange));
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ApiErrorDto> handleValidation(ValidationException ex, ServerWebExchange exchange) {
        return Mono.just(toError(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange));
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Mono<ApiErrorDto> handleAccessDenied(AccessDeniedException ex, ServerWebExchange exchange) {
        return Mono.just(toError(HttpStatus.FORBIDDEN, ex.getMessage(), exchange));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ApiErrorDto> handleAny(Exception ex, ServerWebExchange exchange) {
        return Mono.just(toError(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), exchange));
    }

    private ApiErrorDto toError(HttpStatus status, String message, ServerWebExchange exchange) {
        return new ApiErrorDto(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                exchange.getRequest().getPath().value()
        );
    }
}
