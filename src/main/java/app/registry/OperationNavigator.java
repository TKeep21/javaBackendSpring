package app.registry;

import app.operation.Operation;

import java.util.Collection;
import java.util.Map;

public class OperationNavigator {

    private final Map<String, Operation> operations;

    public OperationNavigator(Map<String, Operation> operations) {
        this.operations = operations;
    }

    public Operation get(String key) {
        return operations.get(key);
    }

    public Collection<Operation> getAll() {
        return operations.values();
    }
}