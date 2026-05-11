package com.example.hw5.domain;

public record ChatDetails(Long id, String title, String description, Long ownerId, String ownerName, long participantsCount) {
}
