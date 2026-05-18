package com.example.hw5.web.dto;

public record ChatUpsertRequest(String title,
                                String description,
                                Long ownerId) {
}
