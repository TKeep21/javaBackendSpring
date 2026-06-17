package com.example.hw5.web.dto;

import java.util.Set;

public record ContactDto(Long id,
                         String name,
                         String email,
                         String phone,
                         Long userId,
                         String username,
                         Set<String> roles) {
}
