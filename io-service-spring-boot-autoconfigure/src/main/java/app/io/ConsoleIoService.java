package app.io;

import java.util.Scanner;

public class ConsoleIoService implements IoService {

    private final Scanner scanner;
    private final boolean returnNullOnEof;

    public ConsoleIoService(boolean returnNullOnEof) {
        this(new Scanner(System.in), returnNullOnEof);
    }

    ConsoleIoService(Scanner scanner, boolean returnNullOnEof) {
        this.scanner = scanner;
        this.returnNullOnEof = returnNullOnEof;
    }

    @Override
    public void print(String message) {
        System.out.print(message);
    }

    @Override
    public void println(String message) {
        System.out.println(message);
    }

    @Override
    public String readLine() {
        if (!scanner.hasNextLine()) {
            return returnNullOnEof ? null : "";
        }
        return scanner.nextLine();
    }
}
