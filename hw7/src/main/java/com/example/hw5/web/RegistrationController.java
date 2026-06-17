package com.example.hw5.web;

import com.example.hw5.security.UserAccountService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.result.view.RedirectView;
import reactor.core.publisher.Mono;

@Controller
public class RegistrationController {

    private final UserAccountService userAccountService;

    public RegistrationController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping(value = "/register", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public Mono<String> registerPage() {
        return Mono.just("""
                <!doctype html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Регистрация</title>
                    <style>
                        body { margin: 0; font-family: Arial, sans-serif; background: #f6f7fb; color: #202124; }
                        main { max-width: 420px; margin: 48px auto; background: #fff; border: 1px solid #dde1e7; padding: 20px; }
                        label { display: block; margin-bottom: 12px; }
                        input { width: 100%; margin-top: 4px; padding: 8px; box-sizing: border-box; }
                        button, a { display: inline-block; margin-top: 8px; }
                    </style>
                </head>
                <body>
                <main>
                    <h1>Регистрация</h1>
                    <form method="post" action="/register">
                        <label>Логин <input name="username" required></label>
                        <label>Пароль <input name="password" type="password" required></label>
                        <label>Имя <input name="name" required></label>
                        <label>Email <input name="email" type="email" required></label>
                        <label>Телефон <input name="phone" required></label>
                        <button type="submit">Создать аккаунт</button>
                    </form>
                    <a href="/login">Войти</a>
                </main>
                </body>
                </html>
                """);
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Mono<RedirectView> register(@RequestParam String username,
                                       @RequestParam String password,
                                       @RequestParam String name,
                                       @RequestParam String email,
                                       @RequestParam String phone) {
        return userAccountService.register(username, password, name, email, phone)
                .thenReturn(new RedirectView("/login?registered"));
    }
}
