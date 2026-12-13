package com.freshmart.ui;

import com.freshmart.exception.K2635743_FreshMartException;
import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.exception.K2635743_ValidationException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_DeliveryTimeSlot;
import com.freshmart.model.K2635743_Invoice;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.order.K2635743_OrderBuilder;
import com.freshmart.service.K2635743_CustomerService;
import com.freshmart.service.K2635743_InventoryService;
import com.freshmart.service.K2635743_OrderService;
import com.freshmart.validation.K2635743_CustomerValidator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Everything a customer can do: account, browsing, searching, ordering, history and cancelling. */
public class K2635743_CustomerMenu extends K2635743_Menu {

    private final K2635743_CustomerService customerService;
    private final K2635743_InventoryService inventoryService;
    private final K2635743_OrderService orderService;
    /** Checks each field as it is typed, so the customer can correct it straight away. */
    private final K2635743_CustomerValidator validator = new K2635743_CustomerValidator();

    public K2635743_CustomerMenu(K2635743_CustomerService customerService, K2635743_InventoryService inventoryService,
                                 K2635743_OrderService orderService, K2635743_InputReader input,
                                 K2635743_TablePrinter printer) {
        super(input, printer);
        this.customerService = customerService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
    }

    @Override
    protected String title() {
        return "Customer menu";
    }

    @Override
    protected String[] options() {
        return new String[] {
                "Register",
                "Update my account",
                "View my notifications",
                "Browse products by category",
                "Search products by name or ID",
                "Place a delivery order",
                "View my order history",
                "Cancel an order"};
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1:
                register();
                break;
            case 2:
                updateAccount();
                break;
            case 3:
                viewNotifications();
                break;
            case 4:
                browseByCategory();
                break;
            case 5:
                searchProducts();
                break;
            case 6:
                placeOrder();
                break;
            case 7:
                viewOrderHistory();
                break;
            case 8:
                cancelOrder();
                break;
            default:
                break;
        }
    }

    private void register() {
        printer.printHeading("Register");
        String nic = readNic();
        String name = readFullName(null);
        String contact = readContactNumber(null);
        String address = readDeliveryAddress(null);
        String email = readEmail(null);
        K2635743_Customer customer = customerService.register(nic, name, contact, address, email);
        printer.printMessage("Welcome, " + customer.getFullName() + ". You are registered with NIC " + customer.getNic() + ".");
    }

    private void updateAccount() {
        K2635743_Customer customer = identifyCustomer();
        printer.printHeading("Update account " + customer.getNic());
        printer.printMessage("Press Enter to keep the value shown in brackets.");
        String name = readFullName(customer.getFullName());
        String contact = readContactNumber(customer.getContactNumber());
        String address = readDeliveryAddress(customer.getDeliveryAddress());
        String email = readEmail(customer.getEmail());
        customerService.updateDetails(customer.getNic(), name, contact, address, email);
        printer.printMessage("Your account has been updated.");
    }

    private void viewNotifications() {
        K2635743_Customer customer = identifyCustomer();
        printer.printHeading("Notifications for " + customer.getFullName());
        printer.printNotifications(customer.getNotifications());
    }

    private void browseByCategory() {
        K2635743_ProductCategory category = readCategory();
        printer.printHeading(category.getDisplayName());
        printer.printProducts(inventoryService.browseByCategory(category));
    }

    private void searchProducts() {
        String term = input.readText("Product name or ID");
        List<K2635743_Product> results = inventoryService.search(term);
        printer.printHeading("Results for '" + term + "'");
        printer.printProducts(results);
    }

    /**
     * The main algorithm, following the flow chart (Fig 22) step by step. The Builder collects the
     * order; a failed check shows why and returns to the step the flow chart names. Typing b leaves.
     */
    private void placeOrder() {
        K2635743_Customer customer = identifyCustomer();
        K2635743_OrderBuilder builder = orderService.newOrder(customer);
        printer.printHeading("New delivery order for " + customer.getFullName());
        printer.printMessage("Only In Stock products can be ordered. Each category must reach its minimum order value.");
        printer.printMessage("Type b at any prompt to abandon the order.");
        while (true) {
            addItems(builder);
            if (!builder.hasItems()) {
                printer.printError("An order must contain at least one product");
                continue;
            }
            readDeliveryDateAndSlot(builder);
            try {
                K2635743_Invoice invoice = orderService.placeOrder(builder);
                printer.printMessage("Order " + invoice.getOrder().getOrderId() + " has been placed.");
                printer.printInvoice(invoice);
                return;
            } catch (K2635743_OrderException e) {
                // For example a category below its minimum: back to choosing products.
                printer.printError("The order was not placed: " + e.getMessage());
            }
        }
    }

    /** Adds products until the customer says no. A rejected product is reported and skipped. */
    private void addItems(K2635743_OrderBuilder builder) {
        do {
            K2635743_ProductCategory category = readCategory();
            printer.printProducts(inventoryService.browseByCategory(category));
            String productId = input.readText("Product ID");
            int quantity = input.readPositiveNumber("Quantity");
            try {
                K2635743_Product product = inventoryService.findById(productId);
                builder.addItem(product, quantity);
                printer.printMessage("Added " + quantity + " x " + product.getName() + ".");
            } catch (K2635743_FreshMartException e) {
                printer.printError(e.getMessage());
            }
        } while (input.confirm("Add another product?"));
    }

    /** Asks for the date and slot until the Builder accepts them (no same-day or past delivery). */
    private void readDeliveryDateAndSlot(K2635743_OrderBuilder builder) {
        K2635743_DeliveryTimeSlot[] slots = K2635743_DeliveryTimeSlot.values();
        String[] labels = new String[slots.length];
        for (int i = 0; i < slots.length; i++) {
            labels[i] = slots[i].getLabel();
        }
        while (true) {
            try {
                LocalDate date = input.readDate("Delivery date, tomorrow or later");
                builder.deliveryDate(date);
                builder.timeSlot(slots[input.readChoice("Choose a delivery time slot", labels)]);
                return;
            } catch (K2635743_OrderException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private void viewOrderHistory() {
        K2635743_Customer customer = identifyCustomer();
        printer.printHeading("Orders for " + customer.getFullName());
        printer.printOrders(orderService.getOrderHistory(customer.getNic()));
    }

    private void cancelOrder() {
        K2635743_Customer customer = identifyCustomer();
        List<K2635743_DeliveryOrder> cancellable = new ArrayList<>();
        for (K2635743_DeliveryOrder order : orderService.getOrderHistory(customer.getNic())) {
            if (order.isCancellable()) {
                cancellable.add(order);
            }
        }
        printer.printHeading("Orders you can cancel (not yet out for delivery)");
        if (cancellable.isEmpty()) {
            printer.printMessage("You have no orders that can still be cancelled.");
            return;
        }
        printer.printOrders(cancellable);
        String orderId = input.readText("Order ID to cancel");
        if (!input.confirm("Cancel order " + orderId.toUpperCase() + "?")) {
            printer.printMessage("The order was not cancelled.");
            return;
        }
        K2635743_DeliveryOrder order = orderService.cancelOrder(customer.getNic(), orderId);
        printer.printMessage("Order " + order.getOrderId() + " is now " + order.getStatusName() + ".");
    }

    /**
     * Asks for the customer's NIC (assumption A9: customers have no password). A badly formed NIC is
     * asked for again; an unregistered one ends the task with "No customer is registered", as in the flow chart.
     */
    private K2635743_Customer identifyCustomer() {
        return customerService.findByNic(readNic());
    }

    private K2635743_ProductCategory readCategory() {
        K2635743_ProductCategory[] categories = K2635743_ProductCategory.values();
        String[] labels = new String[categories.length];
        for (int i = 0; i < categories.length; i++) {
            labels[i] = categories[i].getDisplayName();
        }
        return categories[input.readChoice("Choose a category", labels)];
    }

    // Each read method below asks again until the validator accepts the value.
    // When current is not null, pressing Enter keeps the current value.

    private String readNic() {
        while (true) {
            try {
                return validator.checkNic(input.readLine("NIC (e.g. 200012345678 or 912345678V)"));
            } catch (K2635743_ValidationException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private String readFullName(String current) {
        while (true) {
            String text = input.readLine(withCurrent("Full name", current));
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return validator.checkFullName(text);
            } catch (K2635743_ValidationException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private String readContactNumber(String current) {
        while (true) {
            String text = input.readLine(withCurrent("Contact number (e.g. 0771234567)", current));
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return validator.checkContactNumber(text);
            } catch (K2635743_ValidationException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private String readDeliveryAddress(String current) {
        while (true) {
            String text = input.readLine(withCurrent("Delivery address", current));
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return validator.checkDeliveryAddress(text);
            } catch (K2635743_ValidationException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private String readEmail(String current) {
        while (true) {
            String text = input.readLine(withCurrent("Email", current));
            if (text.isEmpty() && current != null) {
                return current;
            }
            try {
                return validator.checkEmail(text);
            } catch (K2635743_ValidationException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private static String withCurrent(String label, String current) {
        if (current == null) {
            return label;
        }
        return label + " [" + current + "]";
    }
}
