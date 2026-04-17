package io;

import annotations.LogItPleaseWithCustomProxy;

import java.util.Scanner;

public class DeprecatedIoService implements IoService {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    @LogItPleaseWithCustomProxy
    public void print(String message) {

        printDeprecationWarn();
        System.out.print(message);
    }

    @Override
    @LogItPleaseWithCustomProxy
    public void println(String message) {
        printDeprecationWarn();
        System.out.println(message);
    }

    @Override
    @LogItPleaseWithCustomProxy
    public String readLine() {
        printDeprecationWarn();
        if (!scanner.hasNextLine()) {
            return "exit";
        }
        return scanner.nextLine();
    }

    private void printDeprecationWarn() {
        System.out.println("[WARN] this IoService is deprecated!");
    }
}
