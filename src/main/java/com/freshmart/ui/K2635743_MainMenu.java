package com.freshmart.ui;

/** The first screen: choose the customer area or the administrator area. */
public class K2635743_MainMenu extends K2635743_Menu {

    public static final String APP_NAME = "FreshMart Grocery Delivery System";

    private final K2635743_CustomerMenu customerMenu;
    private final K2635743_AdminMenu adminMenu;

    public K2635743_MainMenu(K2635743_CustomerMenu customerMenu, K2635743_AdminMenu adminMenu,
                             K2635743_InputReader input, K2635743_TablePrinter printer) {
        super(input, printer);
        this.customerMenu = customerMenu;
        this.adminMenu = adminMenu;
    }

    public void start() {
        printer.printBanner(APP_NAME);
        printer.printMessage("Type b at any prompt to go back to the menu.");
        run();
        printer.printMessage("Thank you for using FreshMart. Goodbye.");
    }

    @Override
    protected String title() {
        return "Main menu";
    }

    @Override
    protected String[] options() {
        return new String[] {"Customer", "Administrator"};
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1:
                customerMenu.run();
                break;
            case 2:
                adminMenu.run();
                break;
            default:
                break;
        }
    }

    @Override
    protected String exitLabel() {
        return "Exit";
    }
}
