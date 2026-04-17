package io;

import annotations.LogItPleaseWithCustomProxy;

import java.util.Scanner;

public class ConsoleIoService implements IoService {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    @LogItPleaseWithCustomProxy
    public void print(String message) {
        System.out.print(message);
    }

    @Override
    @LogItPleaseWithCustomProxy
    public void println(String message) {
        System.out.println(message);
    }

    @Override
    @LogItPleaseWithCustomProxy
    public String readLine() {
        if (!scanner.hasNextLine()) {
            return "exit";
        }
        return scanner.nextLine();
    }
}
