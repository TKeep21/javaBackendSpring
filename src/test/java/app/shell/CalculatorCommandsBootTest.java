package app.shell;

import app.calculation.ExpressionEvaluationService;
import app.greeting.GreetingService;
import app.localization.LocaleHolder;
import app.localization.LocalizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = CalculatorCommandsBootTest.TestApplication.class,
        properties = {
                "spring.shell.interactive.enabled=false",
                "spring.main.web-application-type=none",
                "app.max-expression-length=100"
        }
)
class CalculatorCommandsBootTest {

    @Autowired
    private CalculatorCommands commands;

    @Autowired
    private LocaleHolder localeHolder;

    @MockBean
    private GreetingService greetingService;

    @BeforeEach
    void setUp() {
        localeHolder.setCurrentLocale(Locale.ENGLISH);
    }

    @Test
    void shouldCalculateExpressionInBootContext() {
        assertEquals("Result: 4", commands.calc("2+2"));
    }

    @Test
    void shouldSwitchLocaleToRussian() {
        commands.locale("ru");

        String result = commands.calc("2+2");
        assertTrue(result.startsWith("Результат:"));
    }

    @Test
    void shouldDelegateGreetingToGreetingService() {
        when(greetingService.greet()).thenReturn("Hello from mock");
        assertEquals("Hello from mock", commands.greet());
    }

    @Test
    void shouldUseIoServiceFromStarter() {
        String ioServiceInfo = commands.ioService();
        assertTrue(ioServiceInfo.contains("ConsoleIoService"));
    }

    @SpringBootConfiguration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import({
            CalculatorCommands.class,
            ExpressionEvaluationService.class,
            LocalizationService.class,
            LocaleHolder.class
    })
    static class TestApplication {
    }
}
