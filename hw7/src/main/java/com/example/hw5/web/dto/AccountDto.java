package com.example.hw5.web.dto;

import java.util.Set;

public record AccountDto(Long userId,
                         String username,
                         Long contactId,
                         Set<String> roles,
                         boolean admin) {
}
