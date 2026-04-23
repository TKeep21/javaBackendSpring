package app.operation;

import org.springframework.stereotype.Component;

@Component
public class FactorialOperation implements Operation {

    private long factorial(int n) {
        if (n>50){
            throw new ArithmeticException("value is too large");
        }
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    @Override
    public String key() {
        return "!";
    }

    @Override
    public int arity() {
        return 1;
    }

    @Override
    public double apply(double... args) {
        double value = args[0];

        if (value < 0) {
            throw new ArithmeticException("Factorial is not defined for negative numbers");
        }

        if (value != Math.floor(value)) {
            throw new ArithmeticException("Factorial is defined only for integers");
        }

        int n = (int) value;
        return factorial(n);
    }
}