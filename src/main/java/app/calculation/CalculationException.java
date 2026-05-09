package app.calculation;

public class CalculationException extends RuntimeException {

    private final String messageCode;
    private final Object[] args;

    public CalculationException(String messageCode, Object... args) {
        super(messageCode);
        this.messageCode = messageCode;
        this.args = args;
    }

    public CalculationException(String messageCode, Throwable cause, Object... args) {
        super(messageCode, cause);
        this.messageCode = messageCode;
        this.args = args;
    }

    public String getMessageCode() {
        return messageCode;
    }

    public Object[] getArgs() {
        return args;
    }
}
