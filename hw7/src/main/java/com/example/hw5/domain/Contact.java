package com.example.hw5.domain;

import java.util.Set;

public record Contact(Long id,
                      String name,
                      String email,
                      String phone,
                      Long userId,
                      String username,
                      Set<String> roles) {
}
