package app.config;

import app.operation.Operation;
import app.registry.OperationNavigator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class OperationConfig {

    @Bean
    public OperationNavigator operationNavigator(
            Operation addOperation,
            Operation subtractOperation,
            Operation multiplyOperation,
            Operation divisionOperation,
            Operation factorialOperation
    ) {
        return new OperationNavigator(Map.of(
                "+", addOperation,
                "-", subtractOperation,
                "*", multiplyOperation,
                "/", divisionOperation,
                "!", factorialOperation
        ));
    }
}