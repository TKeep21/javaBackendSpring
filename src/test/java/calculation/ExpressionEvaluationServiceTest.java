package calculation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpressionEvaluationServiceTest {

    private final ExpressionEvaluationService service = new ExpressionEvaluationService(100);

    @Test
    void shouldEvaluateArithmeticWithParentheses() {
        double result = service.evaluate("(2 + 3) * 4 - 6 / 2");
        assertEquals(17.0, result);
    }

    @Test
    void shouldEvaluateFactorial() {
        double result = service.evaluate("(2 + 3)!");
        assertEquals(120.0, result);
    }

    @Test
    void shouldRejectNegativeFactorial() {
        ArithmeticException exception = assertThrows(ArithmeticException.class, () -> service.evaluate("(-5)!"));
        assertEquals("Factorial is not defined for negative numbers", exception.getMessage());
    }

    @Test
    void shouldRejectNonIntegerFactorial() {
        ArithmeticException exception = assertThrows(ArithmeticException.class, () -> service.evaluate("5.5!"));
        assertEquals("Factorial is defined only for integers", exception.getMessage());
    }

    @Test
    void shouldRejectTooLongExpression() {
        String longExpression = "1".repeat(101);
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> service.evaluate(longExpression));
        assertEquals("Expression is too long", exception.getMessage());
    }

    @Test
    void shouldRejectInvalidExpression() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> service.evaluate("2+*3"));
        assertEquals("Incorrect arithmetic expression: 2+*3", exception.getMessage());
    }
}
