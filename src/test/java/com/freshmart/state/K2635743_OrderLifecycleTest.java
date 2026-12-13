package com.freshmart.state;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_DeliveryTimeSlot;
import com.freshmart.model.K2635743_OrderItem;
import com.freshmart.observer.K2635743_OrderStatusObserver;
import com.freshmart.observer.impl.K2635743_AuditLogObserver;
import com.freshmart.observer.impl.K2635743_CustomerNotificationObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;

import static com.freshmart.K2635743_TestData.CLOCK;
import static com.freshmart.K2635743_TestData.TODAY;
import static com.freshmart.K2635743_TestData.customer;
import static com.freshmart.K2635743_TestData.tomatoes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** State transitions, and the Observer notifications each transition sends. */
class K2635743_OrderLifecycleTest {

    private K2635743_Customer customer;
    private K2635743_DeliveryOrder order;
    private K2635743_AuditLogObserver audit;

    @BeforeEach
    void setUp() {
        customer = customer();
        order = new K2635743_DeliveryOrder("ORD-0001", customer, List.of(new K2635743_OrderItem(tomatoes(), 2)),
                TODAY.plusDays(1), K2635743_DeliveryTimeSlot.MORNING, LocalDateTime.now(CLOCK));
        audit = new K2635743_AuditLogObserver(CLOCK);
        order.attach(new K2635743_CustomerNotificationObserver());
        order.attach(audit);
    }

    @Test
    void newOrderIsPlacedAndCancellable() {
        assertEquals("Placed", order.getStatusName());
        assertTrue(order.isCancellable());
    }

    @Test
    void happyPathPlacedToOutForDeliveryToDelivered() {
        order.dispatch();
        assertEquals("Out for Delivery", order.getStatusName());
        assertFalse(order.isCancellable());
        order.deliver();
        assertEquals("Delivered", order.getStatusName());
    }

    @Test
    void placedOrderCanBeCancelled() {
        order.cancel();
        assertEquals("Cancelled", order.getStatusName());
    }

    @Test
    void orderOutForDeliveryCannotBeCancelled() {
        order.dispatch();
        assertThrows(K2635743_OrderException.class, order::cancel);
        assertEquals("Out for Delivery", order.getStatusName());
    }

    @Test
    void placedOrderCannotSkipToDelivered() {
        assertThrows(K2635743_OrderException.class, order::deliver);
    }

    @Test
    void deliveredOrderAcceptsNoFurtherChange() {
        order.dispatch();
        order.deliver();
        assertThrows(K2635743_OrderException.class, order::dispatch);
        assertThrows(K2635743_OrderException.class, order::deliver);
        assertThrows(K2635743_OrderException.class, order::cancel);
    }

    @Test
    void cancelledOrderAcceptsNoFurtherChange() {
        order.cancel();
        assertThrows(K2635743_OrderException.class, order::dispatch);
        assertThrows(K2635743_OrderException.class, order::deliver);
        assertThrows(K2635743_OrderException.class, order::cancel);
    }

    @Test
    void customerIsNotifiedOfEveryStatusChangeNewestFirst() {
        order.dispatch();
        order.deliver();

        List<String> inbox = customer.getNotifications();
        assertEquals(2, inbox.size());
        assertTrue(inbox.get(0).contains("ORD-0001 is now Delivered (was Out for Delivery)"), inbox.get(0));
        assertTrue(inbox.get(1).contains("ORD-0001 is now Out for Delivery (was Placed)"), inbox.get(1));
    }

    @Test
    void auditLogRecordsTheChangeWithTimestamp() {
        order.cancel();

        assertEquals(List.of("2026-12-02 10:00:00  ORD-0001  200012345678  Placed -> Cancelled"), audit.getEntries());
    }

    @Test
    void rejectedTransitionNotifiesNobody() {
        assertThrows(K2635743_OrderException.class, order::deliver);
        assertTrue(customer.getNotifications().isEmpty());
        assertTrue(audit.getEntries().isEmpty());
    }

    @Test
    void failingObserverDoesNotStopTheOthers() {
        // Put a failing observer between the customer observer and the audit log.
        order.detach(audit);
        order.attach(new K2635743_OrderStatusObserver() {
            @Override
            public void onStatusChanged(K2635743_DeliveryOrder changed, String oldStatus, String newStatus) {
                throw new IllegalStateException("inbox service down");
            }
        });
        order.attach(audit);

        PrintStream originalErr = System.err;
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errors));
        try {
            order.dispatch();
        } finally {
            System.setErr(originalErr);
        }

        assertEquals("Out for Delivery", order.getStatusName());
        assertEquals(1, customer.getNotifications().size());
        assertEquals(1, audit.getEntries().size());
        assertTrue(errors.toString().contains("inbox service down"), errors.toString());
    }

    @Test
    void detachedObserverIsNoLongerNotified() {
        order.detach(audit);
        order.dispatch();
        assertTrue(audit.getEntries().isEmpty());
        assertEquals(1, customer.getNotifications().size());
    }
}
