package com.freshmart.ui;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.model.K2635743_Admin;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.model.K2635743_StockStatus;
import com.freshmart.observer.impl.K2635743_AuditLogObserver;
import com.freshmart.service.K2635743_InventoryService;
import com.freshmart.service.K2635743_OrderService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Product, stock and order management for the administrator. Requires a login first. */
public class K2635743_AdminMenu extends K2635743_Menu {

    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final K2635743_Admin admin;
    private final K2635743_InventoryService inventoryService;
    private final K2635743_OrderService orderService;
    private final K2635743_AuditLogObserver auditLog;

    public K2635743_AdminMenu(K2635743_Admin admin, K2635743_InventoryService inventoryService,
                              K2635743_OrderService orderService, K2635743_AuditLogObserver auditLog,
                              K2635743_InputReader input, K2635743_TablePrinter printer) {
        super(input, printer);
        this.admin = admin;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
        this.auditLog = auditLog;
    }

    /** Asks for the username and password, allowing three attempts, before showing the menu. */
    @Override
    public void run() {
        printer.printHeading("Administrator login");
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            try {
                String username = input.readLine("Username");
                String password = input.readLine("Password");
                if (admin.getUsername().equals(username) && admin.isPasswordCorrect(password)) {
                    printer.printMessage("Welcome, " + admin.getFullName() + ".");
                    super.run();
                    return;
                }
            } catch (K2635743_InputReader.BackRequested e) {
                return;
            }
            printer.printError("Wrong username or password (" + (MAX_LOGIN_ATTEMPTS - attempt) + " attempts left).");
        }
        printer.printError("Too many failed attempts. Returning to the main menu.");
    }

    @Override
    protected String title() {
        return "Administrator menu";
    }

    @Override
    protected String[] options() {
        return new String[] {
                "Add a product",
                "Update a product's name or price",
                "Remove a product",
                "Update stock quantity",
                "Update stock status",
                "View inventory by category",
                "View all orders",
                "Dispatch the next order in the queue",
                "Mark an order delivered",
                "View order audit log"};
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1:
                addProduct();
                break;
            case 2:
                updateProduct();
                break;
            case 3:
                removeProduct();
                break;
            case 4:
                updateStock();
                break;
            case 5:
                updateStockStatus();
                break;
            case 6:
                viewInventory();
                break;
            case 7:
                viewOrders();
                break;
            case 8:
                dispatchOrder();
                break;
            case 9:
                deliverOrder();
                break;
            case 10:
                viewAuditLog();
                break;
            default:
                break;
        }
    }

    @Override
    protected String exitLabel() {
        return "Log out";
    }

    private void addProduct() {
        printer.printHeading("Add a product");
        K2635743_ProductCategory category = readCategory();
        String productId = input.readText("Product ID (e.g. VEG-010)");
        while (inventoryService.productExists(productId)) {
            printer.printError("A product with ID " + productId.toUpperCase() + " already exists");
            productId = input.readText("Product ID (e.g. VEG-010)");
        }
        String name = input.readText("Name");
        BigDecimal price = input.readMoney("Unit price");
        int quantity = input.readWholeNumber("Opening stock quantity");
        K2635743_Product product = new K2635743_Product(productId, name, category, price, quantity);
        inventoryService.addProduct(product);
        printer.printMessage("Added:");
        printOne(product);
    }

    private void updateProduct() {
        K2635743_Product product = readProduct();
        printOne(product);
        printer.printMessage("Press Enter to keep the current name.");
        String name = input.readLine("Name [" + product.getName() + "]");
        if (name.isEmpty()) {
            name = product.getName();
        }
        BigDecimal price = product.getUnitPrice();
        if (input.confirm("Change the unit price (now " + price + ")?")) {
            price = input.readMoney("New unit price");
        }
        printOne(inventoryService.updateProduct(product.getProductId(), name, price));
        printer.printMessage("Product updated. Orders already placed keep their original price.");
    }

    private void removeProduct() {
        K2635743_Product product = readProduct();
        printOne(product);
        if (input.confirm("Remove " + product.getName() + " from the catalogue?")) {
            inventoryService.removeProduct(product.getProductId());
            printer.printMessage("Product " + product.getProductId() + " removed.");
        } else {
            printer.printMessage("Nothing was removed.");
        }
    }

    private void updateStock() {
        K2635743_Product product = readProduct();
        int quantity = input.readWholeNumber("New stock quantity (now " + product.getStockQuantity() + ")");
        K2635743_Product updated = inventoryService.updateStock(product.getProductId(), quantity);
        printOne(updated);
        printer.printMessage("Status set to " + updated.getStockStatus().getDisplayName() + " from the quantity ("
                + "1 to " + K2635743_Product.LOW_STOCK_THRESHOLD + " is Low Stock).");
    }

    private void updateStockStatus() {
        K2635743_Product product = readProduct();
        K2635743_StockStatus[] statuses = K2635743_StockStatus.values();
        String[] labels = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) {
            labels[i] = statuses[i].getDisplayName();
        }
        int choice = input.readChoice("New status for " + product.getName()
                + " (now " + product.getStockStatus().getDisplayName() + ")", labels);
        printOne(inventoryService.updateStockStatus(product.getProductId(), statuses[choice]));
    }

    private void viewInventory() {
        for (K2635743_ProductCategory category : K2635743_ProductCategory.values()) {
            List<K2635743_Product> products = inventoryService.browseByCategory(category);
            printer.printHeading(category.getDisplayName() + " (" + products.size() + " products)");
            printer.printProducts(products);
        }
    }

    private void viewOrders() {
        printer.printHeading("All orders");
        printer.printOrders(orderService.listOrders());
    }

    /** Orders are dispatched first come, first served, from the front of the dispatch queue. */
    private void dispatchOrder() {
        List<K2635743_DeliveryOrder> queue = orderService.getDispatchQueue();
        printer.printHeading("Dispatch queue (first come, first served)");
        printer.printOrders(queue);
        if (queue.isEmpty()) {
            return;
        }
        K2635743_DeliveryOrder next = queue.get(0);
        if (input.confirm("Dispatch the next order, " + next.getOrderId() + " for " + next.getCustomer().getFullName() + "?")) {
            K2635743_DeliveryOrder order = orderService.dispatchNextOrder();
            printer.printMessage("Order " + order.getOrderId() + " is now " + order.getStatusName() + ".");
        } else {
            printer.printMessage("Nothing was dispatched.");
        }
    }

    private void deliverOrder() {
        List<K2635743_DeliveryOrder> onTheWay = orderService.listOrdersWithStatus("Out for Delivery");
        printer.printHeading("Orders out for delivery");
        printer.printOrders(onTheWay);
        if (!onTheWay.isEmpty()) {
            K2635743_DeliveryOrder order = orderService.deliverOrder(input.readText("Order ID delivered"));
            printer.printMessage("Order " + order.getOrderId() + " is now " + order.getStatusName() + ".");
        }
    }

    private void viewAuditLog() {
        printer.printHeading("Order status audit log");
        printer.printNotifications(auditLog.getEntries());
    }

    /** Asks for a product ID until it matches a product. */
    private K2635743_Product readProduct() {
        while (true) {
            try {
                return inventoryService.findById(input.readText("Product ID"));
            } catch (K2635743_NotFoundException e) {
                printer.printError(e.getMessage());
            }
        }
    }

    private K2635743_ProductCategory readCategory() {
        K2635743_ProductCategory[] categories = K2635743_ProductCategory.values();
        String[] labels = new String[categories.length];
        for (int i = 0; i < categories.length; i++) {
            labels[i] = categories[i].getDisplayName();
        }
        return categories[input.readChoice("Category", labels)];
    }

    private void printOne(K2635743_Product product) {
        List<K2635743_Product> list = new ArrayList<>();
        list.add(product);
        printer.printProducts(list);
    }
}
