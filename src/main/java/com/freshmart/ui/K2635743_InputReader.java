package com.freshmart.ui;

import com.freshmart.exception.K2635743_ValidationException;
import com.freshmart.util.K2635743_DateFormat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Reads console input and keeps asking until the answer is valid.
 * Typing b at any prompt abandons the current task and returns to the menu.
 */
public class K2635743_InputReader {

    /** Thrown when the user types b, to leave the current task. */
    public static class BackRequested extends RuntimeException {
        public BackRequested() {
            super("Back to the menu");
        }
    }

    /** Thrown when the input ends (for example Ctrl+Z or Ctrl+D), so the program can exit cleanly. */
    public static class InputClosed extends RuntimeException {
        public InputClosed() {
            super("Input closed");
        }
    }

    /** The menu number that exits or goes back. */
    public static final int BACK = 0;
    private static final String BACK_INPUT = "b";

    private final BufferedReader reader;
    private final K2635743_TablePrinter printer;

    public K2635743_InputReader(InputStream in, K2635743_TablePrinter printer) {
        this.reader = new BufferedReader(new InputStreamReader(in));
        this.printer = printer;
    }

    public static K2635743_InputReader forConsole(K2635743_TablePrinter printer) {
        return new K2635743_InputReader(System.in, printer);
    }

    /** One trimmed line. Throws {@link BackRequested} if the user typed b. */
    public String readLine(String prompt) {
        printer.printPrompt(prompt);
        String line;
        try {
            line = reader.readLine();
        } catch (IOException e) {
            throw new InputClosed();
        }
        if (line == null) {
            throw new InputClosed();
        }
        line = line.trim();
        if (line.equalsIgnoreCase(BACK_INPUT)) {
            throw new BackRequested();
        }
        return line;
    }

    /** A line that is not empty. */
    public String readText(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            printer.printError("A value is required");
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            String text = readLine(prompt + " (" + K2635743_DateFormat.DISPLAY_PATTERN + ")");
            try {
                return K2635743_DateFormat.parse(text);
            } catch (K2635743_ValidationException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    /** A positive amount with at most two decimal places, for example 1250 or 1250.50. */
    public BigDecimal readMoney(String prompt) {
        while (true) {
            String text = readLine(prompt + " (LKR)").replace(",", "");
            BigDecimal amount;
            try {
                amount = new BigDecimal(text);
            } catch (NumberFormatException e) {
                printer.printError("Enter an amount such as 1250 or 1250.50");
                continue;
            }
            if (amount.signum() <= 0) {
                printer.printError("The amount must be greater than zero");
            } else if (amount.stripTrailingZeros().scale() > 2) {
                printer.printError("Use at most 2 decimal places");
            } else {
                return amount;
            }
        }
    }

    /** A number from {@link #BACK} to the highest option. */
    public int readMenuChoice(int highestOption) {
        while (true) {
            int number = parseNumber(readLine("Choose an option"));
            if (number >= BACK && number <= highestOption) {
                return number;
            }
            printer.printError("Enter a number from " + BACK + " to " + highestOption);
        }
    }

    /** A whole number of 1 or more. */
    public int readPositiveNumber(String prompt) {
        while (true) {
            int number = parseNumber(readLine(prompt));
            if (number >= 1) {
                return number;
            }
            printer.printError("Enter a whole number of 1 or more");
        }
    }

    /** A whole number of 0 or more. */
    public int readWholeNumber(String prompt) {
        while (true) {
            int number = parseNumber(readLine(prompt));
            if (number >= 0) {
                return number;
            }
            printer.printError("Enter a whole number of 0 or more");
        }
    }

    /**
     * Lists the labels by number and returns the position (0-based) of the one chosen.
     * Choosing {@link #BACK} leaves the task.
     */
    public int readChoice(String title, String[] labels) {
        printer.printMenu(title, labels, "Back");
        int choice = readMenuChoice(labels.length);
        if (choice == BACK) {
            throw new BackRequested();
        }
        return choice - 1;
    }

    public boolean confirm(String question) {
        while (true) {
            String answer = readLine(question + " (y/n)").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            printer.printError("Answer y or n");
        }
    }

    /** The whole number in the text, or -1 if it is not one. */
    private int parseNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
