package com.example.hw5.web.dto;

public record ChatDto(Long id,
                      String title,
                      String description,
                      Long ownerId,
                      String ownerName,
                      long participantsCount) {
}
