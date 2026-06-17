package com.example.hw5.security;

import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ReactiveDatabaseUserDetailsService implements ReactiveUserDetailsService {

    private final UserAccountService userAccountService;

    public ReactiveDatabaseUserDetailsService(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userAccountService.findByUsername(username)
                .map(user -> User.withUsername(user.username())
                        .password(user.passwordHash())
                        .authorities(user.roles().toArray(String[]::new))
                        .disabled(!user.enabled())
                        .build());
    }
}
