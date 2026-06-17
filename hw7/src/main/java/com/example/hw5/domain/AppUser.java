package com.example.hw5.domain;

import java.util.Set;

public record AppUser(Long id,
                      String username,
                      String passwordHash,
                      boolean enabled,
                      Long contactId,
                      Set<String> roles) {

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
