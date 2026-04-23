package app.operation;

import org.springframework.stereotype.Component;

@Component
public class MultiplyOperation implements Operation{

    @Override
    public String key() {
        return "*";
    }

    @Override
    public int arity() {
        return 2;
    }

    @Override
    public double apply(double... args) {
        return args[0] * args[1];
    }
}
