package com.example.hw5.web;

import com.example.hw5.security.CurrentUserService;
import com.example.hw5.security.UserAccountService;
import com.example.hw5.web.dto.AccountDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/me")
public class AccountRestController {

    private final CurrentUserService currentUserService;

    public AccountRestController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public Mono<AccountDto> me() {
        return currentUserService.currentUser()
                .map(user -> new AccountDto(
                        user.id(),
                        user.username(),
                        user.contactId(),
                        user.roles(),
                        user.hasRole(UserAccountService.ROLE_ADMIN)
                ));
    }
}
