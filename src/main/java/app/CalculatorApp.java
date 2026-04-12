package app;

import calculation.ExpressionEvaluationService;
import io.IoService;
import greeting.GreetingService;
import org.springframework.stereotype.Component;

@Component
public class CalculatorApp {

    private final IoService ioService;
    private final GreetingService greetingService;
    private final ExpressionEvaluationService expressionEvaluationService;

    public CalculatorApp(IoService ioService,
                         GreetingService greetingService,
                         ExpressionEvaluationService expressionEvaluationService) {
        this.ioService = ioService;
        this.greetingService = greetingService;
        this.expressionEvaluationService = expressionEvaluationService;
    }

    public void run() {
        greetingService.greet();

        while (true) {
            ioService.println("Enter arithmetic expression or 'exit':");
            String cmd = ioService.readLine();
            if (cmd == null) {
                ioService.println("Bye!");
                break;
            }

            cmd = cmd.trim();

            if ("exit".equalsIgnoreCase(cmd) || "0".equals(cmd)) {
                ioService.println("Bye!");
                break;
            }

            try {
                double result = expressionEvaluationService.evaluate(cmd);
                ioService.println("Result: " + result);
            } catch (NumberFormatException e) {
                ioService.println("Invalid input");
            } catch (IllegalArgumentException | ArithmeticException e) {
                ioService.println(e.getMessage());
            }
        }
    }
}
