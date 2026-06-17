package com.example.hw5.web.dto;

import java.util.Set;

public record ContactUpsertRequest(String name,
                                   String email,
                                   String phone,
                                   String username,
                                   String password,
                                   Set<String> roles) {
}
