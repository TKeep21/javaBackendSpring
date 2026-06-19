package app;

import config.AppConfig;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class AppContextSmokeTest {

    @Test
    void shouldCreateApplicationContext() {
        assertDoesNotThrow(() -> {
            try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
                context.getBean(CalculatorApp.class);
            }
        });
    }
}
