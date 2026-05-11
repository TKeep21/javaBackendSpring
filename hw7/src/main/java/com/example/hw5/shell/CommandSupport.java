package com.example.hw5.shell;

import com.example.hw5.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class CommandSupport {

    public String execute(Supplier<String> operation) {
        try {
            return operation.get();
        } catch (ServiceException e) {
            StringBuilder builder = new StringBuilder("Ошибка: ").append(e.getMessage());
            if (e.getCause() != null && e.getCause().getMessage() != null && !e.getCause().getMessage().isBlank()) {
                builder.append(" | Причина: ").append(e.getCause().getMessage());
            }
            return builder.toString();
        } catch (Exception e) {
            return "Непредвиденная ошибка: " + e.getMessage();
        }
    }
}
