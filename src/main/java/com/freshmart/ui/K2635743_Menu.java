package com.freshmart.ui;

import com.freshmart.exception.K2635743_FreshMartException;

/**
 * A numbered console menu. Subclasses give the title and option labels, and say what each number
 * does in {@link #handle(int)}. This class runs the loop and turns any business error into a
 * message, so one bad input never ends the program.
 */
public abstract class K2635743_Menu {

    protected final K2635743_InputReader input;
    protected final K2635743_TablePrinter printer;

    protected K2635743_Menu(K2635743_InputReader input, K2635743_TablePrinter printer) {
        this.input = input;
        this.printer = printer;
    }

    protected abstract String title();

    /** The option labels, shown numbered from 1. */
    protected abstract String[] options();

    /** Carries out the option with this number (1 = first option). */
    protected abstract void handle(int choice);

    protected String exitLabel() {
        return "Back";
    }

    /** Shows the menu until the user picks the exit option. */
    public void run() {
        String[] options = options();
        while (true) {
            printer.printMenu(title(), options, exitLabel());
            int choice;
            try {
                choice = input.readMenuChoice(options.length);
            } catch (K2635743_InputReader.BackRequested e) {
                return;
            }
            if (choice == K2635743_InputReader.BACK) {
                return;
            }
            try {
                handle(choice);
            } catch (K2635743_InputReader.BackRequested e) {
                printer.printMessage("Cancelled. Nothing was changed.");
            } catch (K2635743_FreshMartException e) {
                printer.printError(e.getMessage());
            }
        }
    }
}
