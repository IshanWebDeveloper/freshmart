package com.freshmart.service;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_DeliveryTimeSlot;
import com.freshmart.model.K2635743_Invoice;
import com.freshmart.observer.K2635743_OrderStatusObserver;
import com.freshmart.observer.impl.K2635743_AuditLogObserver;
import com.freshmart.observer.impl.K2635743_CustomerNotificationObserver;
import com.freshmart.order.K2635743_OrderBuilder;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import com.freshmart.repository.K2635743_InMemoryOrderRepository;
import com.freshmart.repository.K2635743_InMemoryProductRepository;
import com.freshmart.util.K2635743_OrderIdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.freshmart.K2635743_TestData.CLOCK;
import static com.freshmart.K2635743_TestData.TODAY;
import static com.freshmart.K2635743_TestData.customer;
import static com.freshmart.K2635743_TestData.detergent;
import static com.freshmart.K2635743_TestData.mangoes;
import static com.freshmart.K2635743_TestData.milkPowder;
import static com.freshmart.K2635743_TestData.money;
import static com.freshmart.K2635743_TestData.tomatoes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Placing, cancelling and dispatching orders through the service, including stock movements. */
class K2635743_OrderServiceTest {

    private K2635743_InventoryService inventory;
    private K2635743_OrderService service;
    private K2635743_AuditLogObserver audit;
    private K2635743_Customer customer;

    @BeforeEach
    void setUp() {
        K2635743_InMemoryProductRepository products = new K2635743_InMemoryProductRepository();
        products.save(tomatoes());
        products.save(mangoes());
        products.save(milkPowder());
        products.save(detergent());
        inventory = new K2635743_InventoryService(products);

        K2635743_PricingStrategyRegistry pricing = K2635743_PricingStrategyRegistry.withDefaultStrategies();
        audit = new K2635743_AuditLogObserver(CLOCK);
        List<K2635743_OrderStatusObserver> observers = new ArrayList<>();
        observers.add(new K2635743_CustomerNotificationObserver());
        observers.add(audit);
        service = new K2635743_OrderService(new K2635743_InMemoryOrderRepository(),
                new K2635743_InvoiceService(pricing, new K2635743_OrderIdGenerator("INV"), CLOCK), pricing,
                new K2635743_OrderIdGenerator("ORD"), CLOCK, observers);
        customer = customer();
    }

    private K2635743_Invoice placeWorkedExample() {
        return service.placeOrder(service.newOrder(customer)
                .addItem(inventory.findById("VEG-003"), 2).addItem(inventory.findById("FRU-001"), 3)
                .addItem(inventory.findById("DAI-001"), 2).addItem(inventory.findById("HOU-001"), 1)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2635743_DeliveryTimeSlot.AFTERNOON));
    }

    @Test
    void placingAnOrderIssuesTheInvoice() {
        K2635743_Invoice invoice = placeWorkedExample();

        assertEquals("INV-0001", invoice.getInvoiceNumber());
        assertEquals(money("14188.63"), invoice.getFinalPayable());
        assertEquals(customer, invoice.getCustomer());
        assertEquals(4, invoice.getItems().size());
    }

    @Test
    void placingAnOrderReducesStock() {
        placeWorkedExample();
        assertEquals(23, inventory.findById("VEG-003").getStockQuantity());
        assertEquals(14, inventory.findById("HOU-001").getStockQuantity());
    }

    @Test
    void rejectedOrderLeavesStockAlone() {
        // Vegetables 1 x 1,200 is below the 2,000 minimum, so build() fails after the items were added.
        K2635743_OrderBuilder builder = service.newOrder(customer).addItem(inventory.findById("VEG-003"), 1)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2635743_DeliveryTimeSlot.MORNING);
        assertThrows(K2635743_OrderException.class, () -> service.placeOrder(builder));
        assertEquals(25, inventory.findById("VEG-003").getStockQuantity());
        assertEquals(0, service.listOrders().size());
    }

    @Test
    void cancellingRestoresStockAndNotifies() {
        String orderId = placeWorkedExample().getOrder().getOrderId();

        K2635743_DeliveryOrder cancelled = service.cancelOrder(customer.getNic(), orderId);

        assertEquals("Cancelled", cancelled.getStatusName());
        assertEquals(25, inventory.findById("VEG-003").getStockQuantity());
        // One notification for placing, one for cancelling; the newest is first.
        assertEquals(2, customer.getNotifications().size());
        assertTrue(customer.getNotifications().get(0).contains("now Cancelled (was Placed)"));
        assertEquals(2, audit.getEntries().size());
    }

    @Test
    void placingAnOrderNotifiesTheCustomerAndAuditLog() {
        String orderId = placeWorkedExample().getOrder().getOrderId();

        assertEquals(1, customer.getNotifications().size());
        assertEquals("Your order " + orderId + " is now Placed (was New).", customer.getNotifications().get(0));
        assertEquals("2026-12-02 10:00:00  " + orderId + "  200012345678  New -> Placed", audit.getEntries().get(0));
    }

    @Test
    void rejectedOrderNotifiesNobody() {
        K2635743_OrderBuilder builder = service.newOrder(customer).addItem(inventory.findById("VEG-003"), 1)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2635743_DeliveryTimeSlot.MORNING);
        assertThrows(K2635743_OrderException.class, () -> service.placeOrder(builder));
        assertEquals(0, customer.getNotifications().size());
        assertEquals(0, audit.getEntries().size());
    }

    @Test
    void cancellingAfterDispatchIsRejectedAndStockStaysTaken() {
        String orderId = placeWorkedExample().getOrder().getOrderId();
        service.dispatchNextOrder();

        assertThrows(K2635743_OrderException.class, () -> service.cancelOrder(customer.getNic(), orderId));
        assertEquals(23, inventory.findById("VEG-003").getStockQuantity());
    }

    @Test
    void customerCannotCancelSomeoneElsesOrder() {
        String orderId = placeWorkedExample().getOrder().getOrderId();
        assertThrows(K2635743_NotFoundException.class, () -> service.cancelOrder("912345678V", orderId));
    }

    @Test
    void cancellingAfterProductRemovalStillWorks() {
        String orderId = placeWorkedExample().getOrder().getOrderId();
        inventory.removeProduct("VEG-003");
        assertEquals("Cancelled", service.cancelOrder(customer.getNic(), orderId).getStatusName());
    }

    @Test
    void orderHistoryListsOnlyThatCustomersOrders() {
        placeWorkedExample();
        assertEquals(1, service.getOrderHistory(customer.getNic()).size());
        assertEquals(0, service.getOrderHistory("912345678V").size());
    }

    @Test
    void orderHistoryKeepsThePriceAtTimeOfOrder() {
        placeWorkedExample();
        inventory.updateProduct("VEG-003", "Tomatoes 1kg", money("1500.00"));
        assertEquals(money("1200.00"), service.getOrderHistory(customer.getNic()).get(0).getItems().get(0).getUnitPrice());
    }

    @Test
    void ordersCanBeListedByStatus() {
        placeWorkedExample();
        assertEquals(1, service.listOrdersWithStatus("Placed").size());
        service.dispatchNextOrder();
        assertEquals(0, service.listOrdersWithStatus("Placed").size());
        assertEquals(1, service.listOrdersWithStatus("Out for Delivery").size());
    }

    @Test
    void ordersAreDispatchedFirstComeFirstServed() {
        String first = placeWorkedExample().getOrder().getOrderId();
        String second = placeWorkedExample().getOrder().getOrderId();
        assertEquals(2, service.getDispatchQueue().size());

        assertEquals(first, service.dispatchNextOrder().getOrderId());
        assertEquals(second, service.dispatchNextOrder().getOrderId());
        assertEquals(0, service.getDispatchQueue().size());
    }

    @Test
    void cancelledOrderLeavesTheDispatchQueue() {
        String first = placeWorkedExample().getOrder().getOrderId();
        String second = placeWorkedExample().getOrder().getOrderId();
        service.cancelOrder(customer.getNic(), first);

        assertEquals(1, service.getDispatchQueue().size());
        assertEquals(second, service.dispatchNextOrder().getOrderId());
    }

    @Test
    void dispatchingFromAnEmptyQueueIsRejected() {
        assertThrows(K2635743_OrderException.class, () -> service.dispatchNextOrder());
    }

    @Test
    void unknownOrderIdIsNotFound() {
        assertThrows(K2635743_NotFoundException.class, () -> service.deliverOrder("ORD-9999"));
    }
}
