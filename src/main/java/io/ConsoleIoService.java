package io;

import java.util.Scanner;
public class ConsoleIoService implements IoService {
    private final Scanner scanner = new Scanner(System.in);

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
            return "exit";
        }
        return scanner.nextLine();
    }
}
