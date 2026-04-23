package app.calculation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringJUnitConfig
@ContextConfiguration(classes = ExpressionEvaluationServiceSpringContextTest.TestConfig.class)
@TestPropertySource(properties = "app.max-expression-length=20")
class ExpressionEvaluationServiceSpringContextTest {

    @Autowired
    private ExpressionEvaluationService expressionEvaluationService;

    @Test
    void shouldEvaluateExpressionInPureSpringContext() {
        double result = expressionEvaluationService.evaluate("(2 + 3) * 4");
        assertEquals(20.0, result);
    }

    @Test
    void shouldReturnLocalizedCodeForTooLongExpression() {
        CalculationException exception = assertThrows(
                CalculationException.class,
                () -> expressionEvaluationService.evaluate("123456789012345678901")
        );

        assertEquals("calculator.expression.tooLong", exception.getMessageCode());
        assertEquals(20, exception.getArgs()[0]);
    }

    @Test
    void shouldReturnLocalizedCodeForNegativeFactorial() {
        CalculationException exception = assertThrows(
                CalculationException.class,
                () -> expressionEvaluationService.evaluate("(-5)!")
        );

        assertEquals("calculator.factorial.negative", exception.getMessageCode());
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfig {

        @Bean
        static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
            return new PropertySourcesPlaceholderConfigurer();
        }

        @Bean
        ExpressionEvaluationService expressionEvaluationService(
                @Value("${app.max-expression-length}") int maxExpressionLength
        ) {
            return new ExpressionEvaluationService(maxExpressionLength);
        }
    }
}
