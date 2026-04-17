package calculation;

import annotations.LogItPleaseWithAspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.expression.EvaluationException;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.ParseException;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;

@Service
public class ExpressionEvaluationService {

    private final ExpressionParser parser = new SpelExpressionParser();
    private final Method factorialMethod;
    private final int maxExpressionLength;

    public ExpressionEvaluationService(@Value("${app.max-expression-length}") int maxExpressionLength) {
        this.maxExpressionLength = maxExpressionLength;
        try {
            this.factorialMethod = ExpressionEvaluationService.class.getDeclaredMethod("factorial", double.class);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Failed to initialize factorial function", e);
        }
    }

    @LogItPleaseWithAspect
    public double evaluate(String rawExpression) {
        if (rawExpression == null || rawExpression.isBlank()) {
            throw new IllegalArgumentException("Expression cannot be empty");
        }

        String expressionToCheck = rawExpression.trim();
        if (expressionToCheck.length() > maxExpressionLength) {
            throw new IllegalArgumentException("Expression is too long");
        }

        String spelExpression = normalizeFactorials(expressionToCheck);
        spelExpression = spelExpression.replaceAll("(?<!#)\\bfact\\(", "#fact(");
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.registerFunction("fact", factorialMethod);

        try {
            Expression expression = parser.parseExpression(spelExpression);
            Number result = expression.getValue(context, Number.class);
            if (result == null) {
                throw new IllegalArgumentException("Expression produced no result");
            }
            return result.doubleValue();
        } catch (ParseException e) {
            throw new IllegalArgumentException("Incorrect arithmetic expression: " + rawExpression, e);
        } catch (EvaluationException e) {
            throw mapEvaluationError(e, rawExpression);
        }
    }

    private String normalizeFactorials(String expression) {
        StringBuilder result = new StringBuilder(expression.replaceAll("\\s+", ""));

        for (int i = 0; i < result.length(); i++) {
            if (result.charAt(i) != '!') {
                continue;
            }

            int operandStart = findOperandStart(result, i - 1);
            if (operandStart < 0) {
                throw new IllegalArgumentException("Incorrect factorial syntax");
            }

            String operand = result.substring(operandStart, i);
            String replacement = "#fact(" + operand + ")";
            result.replace(operandStart, i + 1, replacement);
            i = operandStart + replacement.length() - 1;
        }

        return result.toString();
    }

    private int findOperandStart(CharSequence expression, int endIndex) {
        if (endIndex < 0) {
            return -1;
        }

        char endChar = expression.charAt(endIndex);
        if (endChar == ')') {
            int depth = 0;
            int bracketStart = -1;
            for (int i = endIndex; i >= 0; i--) {
                char current = expression.charAt(i);
                if (current == ')') {
                    depth++;
                } else if (current == '(') {
                    depth--;
                    if (depth == 0) {
                        bracketStart = i;
                        break;
                    }
                }
            }

            if (bracketStart < 0) {
                return -1;
            }

            int start = bracketStart;
            while (start > 0) {
                char current = expression.charAt(start - 1);
                if (Character.isLetterOrDigit(current) || current == '_') {
                    start--;
                    continue;
                }
                break;
            }
            return start;
        }

        if (Character.isDigit(endChar) || endChar == '.') {
            int start = endIndex;
            while (start >= 0) {
                char current = expression.charAt(start);
                if (Character.isDigit(current) || current == '.') {
                    start--;
                    continue;
                }
                break;
            }
            return start + 1;
        }

        return -1;
    }

    @SuppressWarnings("unused")
    public static long factorial(double value) {
        if (!Double.isFinite(value)) {
            throw new ArithmeticException("Factorial input should be a finite number");
        }

        if (value < 0) {
            throw new ArithmeticException("Factorial is not defined for negative numbers");
        }

        if (value != Math.floor(value)) {
            throw new ArithmeticException("Factorial is defined only for integers");
        }

        int n = (int) value;
        if (n > 20) {
            throw new ArithmeticException("Factorial is too large");
        }

        long result = 1L;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    private RuntimeException mapEvaluationError(EvaluationException exception, String rawExpression) {
        Throwable root = rootCauseOf(exception);
        if (root instanceof ArithmeticException arithmeticException) {
            return new ArithmeticException(arithmeticException.getMessage());
        }

        return new IllegalArgumentException("Incorrect arithmetic expression: " + rawExpression, exception);
    }

    private Throwable rootCauseOf(Throwable throwable) {
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root;
    }
}
