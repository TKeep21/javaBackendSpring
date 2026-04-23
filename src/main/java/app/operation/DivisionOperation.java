package app.operation;

import org.springframework.stereotype.Component;

@Component
public class DivisionOperation implements Operation {

    @Override
    public String key() {
        return "/";
    }

    @Override
    public int arity() {
        return 2;
    }

    @Override
    public double apply(double... args) {
        if (args[1] == 0){
            throw new ArithmeticException("Division by zero is forbidden");
        }
        return args[0]/args[1];
    }
}
