package com.freshmart;

import com.freshmart.model.K2635743_Admin;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryTimeSlot;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.observer.K2635743_OrderStatusObserver;
import com.freshmart.observer.impl.K2635743_AuditLogObserver;
import com.freshmart.observer.impl.K2635743_CustomerNotificationObserver;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import com.freshmart.repository.K2635743_InMemoryCustomerRepository;
import com.freshmart.repository.K2635743_InMemoryOrderRepository;
import com.freshmart.repository.K2635743_InMemoryProductRepository;
import com.freshmart.service.K2635743_CustomerService;
import com.freshmart.service.K2635743_InventoryService;
import com.freshmart.service.K2635743_InvoiceService;
import com.freshmart.service.K2635743_OrderService;
import com.freshmart.ui.K2635743_AdminMenu;
import com.freshmart.ui.K2635743_CustomerMenu;
import com.freshmart.ui.K2635743_InputReader;
import com.freshmart.ui.K2635743_MainMenu;
import com.freshmart.ui.K2635743_TablePrinter;
import com.freshmart.util.K2635743_OrderIdGenerator;
import com.freshmart.validation.K2635743_CustomerValidator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Entry point: creates every object, wires them together, loads the demo data and starts the main menu.
 * <p>
 * Run with {@code -Dfreshmart.now=2026-12-02T10:00} to fix "now" at that moment,
 * which makes the same-day delivery rule easy to demonstrate.
 */
public final class K2635743_FreshMartApp {

    static final String DEMO_ADMIN_PASSWORD = "admin123";
    static final String TEST_NOW_PROPERTY = "freshmart.now";

    private K2635743_FreshMartApp() {
    }

    public static void main(String[] args) {
        K2635743_TablePrinter printer = K2635743_TablePrinter.forConsole();
        K2635743_InputReader input = K2635743_InputReader.forConsole(printer);
        Clock clock = createClock(System.getProperty(TEST_NOW_PROPERTY), ZoneId.of("Asia/Colombo"));
        try {
            createMainMenu(clock, input, printer).start();
        } catch (K2635743_InputReader.InputClosed e) {
            printer.printMessage("Input closed. Goodbye.");
        }
    }

    /** The real clock, or a clock stopped at the given date and time (for demonstrations and testing). */
    static Clock createClock(String testNow, ZoneId zone) {
        if (testNow == null || testNow.isBlank()) {
            return Clock.system(zone);
        }
        LocalDateTime now = LocalDateTime.parse(testNow.trim());
        return Clock.fixed(now.atZone(zone).toInstant(), zone);
    }

    static K2635743_MainMenu createMainMenu(Clock clock, K2635743_InputReader input, K2635743_TablePrinter printer) {
        K2635743_InMemoryProductRepository products = new K2635743_InMemoryProductRepository();
        K2635743_InMemoryCustomerRepository customers = new K2635743_InMemoryCustomerRepository();
        loadSeedData(products, customers);

        K2635743_PricingStrategyRegistry pricing = K2635743_PricingStrategyRegistry.withDefaultStrategies();
        K2635743_InventoryService inventoryService = new K2635743_InventoryService(products);
        K2635743_CustomerService customerService = new K2635743_CustomerService(customers, new K2635743_CustomerValidator());
        K2635743_InvoiceService invoiceService =
                new K2635743_InvoiceService(pricing, new K2635743_OrderIdGenerator("INV"), clock);

        K2635743_AuditLogObserver auditLog = new K2635743_AuditLogObserver(clock);
        List<K2635743_OrderStatusObserver> observers = new ArrayList<>();
        observers.add(new K2635743_CustomerNotificationObserver());
        observers.add(auditLog);
        K2635743_OrderService orderService = new K2635743_OrderService(new K2635743_InMemoryOrderRepository(),
                invoiceService, pricing, new K2635743_OrderIdGenerator("ORD"), clock, observers);
        loadSeedOrders(orderService, products, customers, clock);

        K2635743_Admin admin = new K2635743_Admin("admin", "Store Administrator", DEMO_ADMIN_PASSWORD);
        K2635743_CustomerMenu customerMenu =
                new K2635743_CustomerMenu(customerService, inventoryService, orderService, input, printer);
        K2635743_AdminMenu adminMenu =
                new K2635743_AdminMenu(admin, inventoryService, orderService, auditLog, input, printer);
        return new K2635743_MainMenu(customerMenu, adminMenu, input, printer);
    }

    /**
     * Demo catalogue and customers. Every category has In Stock products priced so its minimum can be
     * met or missed, plus Low Stock and Out of Stock items to show that those cannot be ordered.
     */
    static void loadSeedData(K2635743_InMemoryProductRepository products, K2635743_InMemoryCustomerRepository customers) {
        K2635743_ProductCategory veg = K2635743_ProductCategory.VEGETABLES;
        K2635743_ProductCategory fruit = K2635743_ProductCategory.FRUITS;
        K2635743_ProductCategory dairy = K2635743_ProductCategory.DAIRY;
        K2635743_ProductCategory home = K2635743_ProductCategory.HOUSEHOLD_ESSENTIALS;

        products.save(new K2635743_Product("VEG-001", "Carrots 1kg", veg, new BigDecimal("450.00"), 40));
        products.save(new K2635743_Product("VEG-002", "Leeks 1kg", veg, new BigDecimal("380.00"), 30));
        products.save(new K2635743_Product("VEG-003", "Tomatoes 1kg", veg, new BigDecimal("1200.00"), 25));
        products.save(new K2635743_Product("VEG-004", "Green chillies 250g", veg, new BigDecimal("300.00"), 4));
        products.save(new K2635743_Product("VEG-005", "Pumpkin 1kg", veg, new BigDecimal("220.00"), 0));
        products.save(new K2635743_Product("FRU-001", "Mangoes 1kg", fruit, new BigDecimal("900.00"), 30));
        products.save(new K2635743_Product("FRU-002", "Bananas (Ambul) 1kg", fruit, new BigDecimal("350.00"), 50));
        products.save(new K2635743_Product("FRU-003", "Apples 1kg", fruit, new BigDecimal("1500.00"), 3));
        products.save(new K2635743_Product("FRU-004", "Papaya 1kg", fruit, new BigDecimal("400.00"), 20));
        products.save(new K2635743_Product("DAI-001", "Milk powder 400g", dairy, new BigDecimal("1650.00"), 30));
        products.save(new K2635743_Product("DAI-002", "Fresh milk 1L", dairy, new BigDecimal("520.00"), 40));
        products.save(new K2635743_Product("DAI-003", "Yoghurt 4-pack", dairy, new BigDecimal("480.00"), 25));
        products.save(new K2635743_Product("DAI-004", "Cheddar cheese 200g", dairy, new BigDecimal("1350.00"), 0));
        products.save(new K2635743_Product("HOU-001", "Laundry detergent 4kg", home, new BigDecimal("4200.00"), 15));
        products.save(new K2635743_Product("HOU-002", "Dishwash liquid 500ml", home, new BigDecimal("650.00"), 30));
        products.save(new K2635743_Product("HOU-003", "Toilet paper 10 rolls", home, new BigDecimal("1800.00"), 20));
        products.save(new K2635743_Product("HOU-004", "Floor cleaner 1L", home, new BigDecimal("950.00"), 2));

        customers.save(new K2635743_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 12, Galle Road, Colombo 03", "nimal.perera@example.com"));
        customers.save(new K2635743_Customer("912345678V", "Kumari Silva", "0712345678",
                "45 Temple Road, Kandy", "kumari.silva@example.com"));
    }

    /**
     * Demo orders, placed through the normal Builder and service so they obey every rule,
     * then moved through the lifecycle so there is one order in each status.
     */
    static void loadSeedOrders(K2635743_OrderService orderService, K2635743_InMemoryProductRepository products,
                               K2635743_InMemoryCustomerRepository customers, Clock clock) {
        K2635743_Customer nimal = customers.findById("200012345678");
        K2635743_Customer kumari = customers.findById("912345678V");
        LocalDate tomorrow = LocalDate.now(clock).plusDays(1);

        // ORD-0001: delivered
        String delivered = orderService.placeOrder(orderService.newOrder(nimal)
                .addItem(products.findById("VEG-003"), 2)
                .addItem(products.findById("FRU-001"), 3)
                .deliveryDate(tomorrow)
                .timeSlot(K2635743_DeliveryTimeSlot.MORNING)).getOrder().getOrderId();
        orderService.dispatchNextOrder(); // ORD-0001 is the only order in the queue
        orderService.deliverOrder(delivered);

        // ORD-0002: out for delivery
        orderService.placeOrder(orderService.newOrder(nimal)
                .addItem(products.findById("DAI-001"), 2)
                .deliveryDate(tomorrow)
                .timeSlot(K2635743_DeliveryTimeSlot.AFTERNOON));
        orderService.dispatchNextOrder(); // ORD-0002 is now at the front of the queue

        // ORD-0003: placed, so it can still be cancelled
        orderService.placeOrder(orderService.newOrder(nimal)
                .addItem(products.findById("HOU-001"), 1)
                .deliveryDate(tomorrow.plusDays(1))
                .timeSlot(K2635743_DeliveryTimeSlot.EVENING));

        // ORD-0004: cancelled
        String cancelled = orderService.placeOrder(orderService.newOrder(nimal)
                .addItem(products.findById("VEG-001"), 5)
                .deliveryDate(tomorrow.plusDays(2))
                .timeSlot(K2635743_DeliveryTimeSlot.MORNING)).getOrder().getOrderId();
        orderService.cancelOrder(nimal.getNic(), cancelled);

        // ORD-0005: another customer's placed order
        orderService.placeOrder(orderService.newOrder(kumari)
                .addItem(products.findById("FRU-002"), 8)
                .addItem(products.findById("DAI-002"), 6)
                .deliveryDate(tomorrow)
                .timeSlot(K2635743_DeliveryTimeSlot.EVENING));
    }
}
