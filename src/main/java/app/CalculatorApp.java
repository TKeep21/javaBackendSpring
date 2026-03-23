package app;

import io.IoService;
import operation.Operation;
import org.springframework.stereotype.Component;
import registry.OperationNavigator;

@Component
public class CalculatorApp {

    private final IoService ioService;
    private final OperationNavigator navigator;

    public CalculatorApp(IoService ioService, OperationNavigator navigator) {
        this.ioService = ioService;
        this.navigator = navigator;
    }

    public void run() {
        while (true) {
            printMenu();

            String cmd = ioService.readLine().trim();

            if ("exit".equalsIgnoreCase(cmd) || "0".equals(cmd)) {
                ioService.println("Bye!");
                break;
            }

            Operation operation = navigator.get(cmd);
            if (operation == null) {
                ioService.println("Unknown operation");
                continue;
            }

            try {
                double result = executeOperation(operation);
                ioService.println("Result: " + result);
            } catch (NumberFormatException e) {
                ioService.println("Invalid number");
            } catch (IllegalArgumentException | ArithmeticException e) {
                ioService.println(e.getMessage());
            }
        }
    }

    private void printMenu() {
        ioService.print("Available operations: ");
        for (Operation op : navigator.getAll()) {
            ioService.print(op.key() + " ");
        }
        ioService.println("exit");
    }

    private double executeOperation(Operation operation) {
        if (operation.arity() == 1) {
            double a = readDouble("Enter one number: ");
            return operation.apply(a);
        }

        double a = readDouble("Enter first number: ");
        double b = readDouble("Enter second number: ");
        return operation.apply(a, b);
    }

    private double readDouble(String prompt) {
        ioService.print(prompt);
        return Double.parseDouble(ioService.readLine().trim());
    }
}
