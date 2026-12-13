package com.freshmart.ui;

import com.freshmart.billing.K2635743_BillLine;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_Invoice;
import com.freshmart.model.K2635743_OrderItem;
import com.freshmart.model.K2635743_Product;
import com.freshmart.util.K2635743_DateFormat;
import com.freshmart.util.K2635743_MoneyFormat;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

/** All console output goes through here, so the screens look the same everywhere. */
public class K2635743_TablePrinter {

    private static final String INDENT = "  ";
    // Column layouts: %-Ns is left-aligned text N wide, %Ns is right-aligned (used for numbers and money).
    private static final String PRODUCT_ROW = "%-8s  %-24s  %-20s  %14s  %5s  %-12s";
    private static final String ORDER_ROW = "%-8s  %-16s  %-13s  %-21s  %5s  %14s  %-16s";
    private static final String ITEM_ROW = "%-10s  %-24s  %-20s  %14s  %4s  %14s";
    private static final String AMOUNT_ROW = "%-40s%18s";

    private final PrintStream out;

    public K2635743_TablePrinter(PrintStream out) {
        this.out = out;
    }

    public static K2635743_TablePrinter forConsole() {
        return new K2635743_TablePrinter(System.out);
    }

    public void printBanner(String title) {
        String rule = "=".repeat(title.length() + 8);
        out.println();
        out.println(INDENT + rule);
        out.println(INDENT + "    " + title);
        out.println(INDENT + rule);
    }

    public void printHeading(String title) {
        out.println();
        out.println(INDENT + title);
        out.println(INDENT + "-".repeat(title.length()));
    }

    public void printMenu(String title, String[] labels, String exitLabel) {
        printHeading(title);
        for (int i = 0; i < labels.length; i++) {
            out.println(INDENT + (i + 1) + ". " + labels[i]);
        }
        out.println(INDENT + K2635743_InputReader.BACK + ". " + exitLabel);
    }

    public void printMessage(String message) {
        out.println(INDENT + message);
    }

    public void printError(String message) {
        out.println(INDENT + "! " + message);
    }

    public void printPrompt(String prompt) {
        out.print(INDENT + prompt + ": ");
        out.flush();
    }

    public void printProducts(List<K2635743_Product> products) {
        if (products.isEmpty()) {
            printMessage("No products found.");
            return;
        }
        printRow(String.format(PRODUCT_ROW, "ID", "Name", "Category", "Unit price", "Stock", "Status"));
        for (K2635743_Product p : products) {
            printRow(String.format(PRODUCT_ROW, p.getProductId(), p.getName(), p.getCategory().getDisplayName(),
                    K2635743_MoneyFormat.format(p.getUnitPrice()), p.getStockQuantity(),
                    p.getStockStatus().getDisplayName()));
        }
    }

    public void printOrders(List<K2635743_DeliveryOrder> orders) {
        if (orders.isEmpty()) {
            printMessage("No orders found.");
            return;
        }
        printRow(String.format(ORDER_ROW, "Order ID", "Customer", "Delivery date", "Time slot", "Items",
                "Product total", "Status"));
        for (K2635743_DeliveryOrder o : orders) {
            printRow(String.format(ORDER_ROW, o.getOrderId(), o.getCustomer().getFullName(),
                    K2635743_DateFormat.format(o.getDeliveryDate()), o.getTimeSlot().getLabel(), o.getItems().size(),
                    K2635743_MoneyFormat.format(productTotal(o)), o.getStatusName()));
        }
    }

    public void printInvoice(K2635743_Invoice invoice) {
        K2635743_Customer customer = invoice.getCustomer();
        K2635743_DeliveryOrder order = invoice.getOrder();
        printBanner("FreshMart invoice " + invoice.getInvoiceNumber());
        printMessage("Issued:        " + K2635743_DateFormat.format(invoice.getIssuedAt().toLocalDate()));
        printMessage("Order:         " + order.getOrderId() + " (" + order.getStatusName() + ")");
        printMessage("Delivery:      " + K2635743_DateFormat.format(order.getDeliveryDate()) + ", "
                + order.getTimeSlot().getLabel());
        printHeading("Customer");
        printMessage("Name:          " + customer.getFullName());
        printMessage("NIC:           " + customer.getNic());
        printMessage("Contact:       " + customer.getContactNumber());
        printMessage("Email:         " + customer.getEmail());
        printMessage("Deliver to:    " + customer.getDeliveryAddress());
        printHeading("Items");
        printRow(String.format(ITEM_ROW, "Product ID", "Name", "Category", "Unit price", "Qty", "Line total"));
        for (K2635743_OrderItem item : invoice.getItems()) {
            printRow(String.format(ITEM_ROW, item.getProductId(), item.getProductName(),
                    item.getCategory().getDisplayName(), K2635743_MoneyFormat.format(item.getUnitPrice()),
                    item.getQuantity(), K2635743_MoneyFormat.format(item.getLineTotal())));
        }
        printHeading("Bill");
        for (K2635743_BillLine line : invoice.getBillLines()) {
            printAmount(line.getLabel(), line.getAmount());
        }
        printMessage("-".repeat(58));
        printAmount("Final payable", invoice.getFinalPayable());
    }

    /** A numbered list of messages, such as a customer's notifications or the audit log. */
    public void printNotifications(List<String> messages) {
        if (messages.isEmpty()) {
            printMessage("Nothing to show yet.");
            return;
        }
        for (int i = 0; i < messages.size(); i++) {
            printMessage((i + 1) + ". " + messages.get(i));
        }
    }

    private void printAmount(String label, BigDecimal amount) {
        printRow(String.format(AMOUNT_ROW, label, K2635743_MoneyFormat.format(amount)));
    }

    private void printRow(String row) {
        out.println(INDENT + row.stripTrailing());
    }

    private static BigDecimal productTotal(K2635743_DeliveryOrder order) {
        BigDecimal total = BigDecimal.ZERO;
        for (K2635743_OrderItem item : order.getItems()) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }
}
