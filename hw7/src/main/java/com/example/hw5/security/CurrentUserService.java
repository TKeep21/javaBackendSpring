package com.example.hw5.security;

import com.example.hw5.domain.AppUser;
import com.example.hw5.exception.ValidationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CurrentUserService {

    private final UserAccountService userAccountService;

    public CurrentUserService(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    public Mono<AppUser> currentUser() {
        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getName)
                .flatMap(userAccountService::findByUsername)
                .switchIfEmpty(Mono.error(new AccessDeniedException("Требуется аутентификация")));
    }

    public Mono<Long> currentContactId() {
        return currentUser()
                .map(AppUser::contactId)
                .switchIfEmpty(Mono.error(new AccessDeniedException("У пользователя нет связанного контакта")))
                .flatMap(contactId -> contactId == null
                        ? Mono.error(new ValidationException("У пользователя нет связанного контакта"))
                        : Mono.just(contactId));
    }

    public Mono<Boolean> isCurrentUserAdmin() {
        return currentUser()
                .map(user -> user.hasRole(UserAccountService.ROLE_ADMIN))
                .defaultIfEmpty(false);
    }
}
