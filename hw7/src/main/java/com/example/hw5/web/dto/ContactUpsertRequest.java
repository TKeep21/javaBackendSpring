package com.example.hw5.web.dto;

public record ContactUpsertRequest(String name,
                                   String email,
                                   String phone) {
}
