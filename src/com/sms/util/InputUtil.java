package com.sms.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class InputUtil {
    private static final Scanner SCANNER = new Scanner(System.in);

    private InputUtil() {
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    public static LocalDate readDate(String prompt) {
        while (true) {
            String value = readLine(prompt + " (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use yyyy-MM-dd, for example 2026-03-14.");
            }
        }
    }

    public static <T extends Enum<T>> T readEnum(String prompt, Class<T> enumType) {
        T[] constants = enumType.getEnumConstants();
        String[] names = new String[constants.length];
        for (int i = 0; i < constants.length; i++) {
            names[i] = constants[i].name();
        }
        String options = String.join(", ", names);
        while (true) {
            String value = readLine(prompt + " (" + options + "): ").toUpperCase();
            for (T constant : constants) {
                if (constant.name().equals(value)) {
                    return constant;
                }
            }
            System.out.println("Invalid option. Choose one of: " + options);
        }
    }

    public static boolean confirm(String prompt) {
        String value = readLine(prompt).toLowerCase();
        return value.equals("y") || value.equals("yes");
    }

    public static void pause() {
        System.out.print("\nPress Enter to continue...");
        SCANNER.nextLine();
    }
}
