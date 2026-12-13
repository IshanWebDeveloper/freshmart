package com.freshmart.observer.impl;

import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.observer.K2635743_OrderStatusObserver;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Keeps a time-stamped record of every order status change, for the administrator. */
public class K2635743_AuditLogObserver implements K2635743_OrderStatusObserver {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Clock clock;
    private final List<String> entries = new ArrayList<>();

    public K2635743_AuditLogObserver(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void onStatusChanged(K2635743_DeliveryOrder order, String oldStatus, String newStatus) {
        entries.add(TIMESTAMP.format(LocalDateTime.now(clock)) + "  " + order.getOrderId() + "  "
                + order.getCustomer().getNic() + "  " + oldStatus + " -> " + newStatus);
    }

    public List<String> getEntries() {
        return new ArrayList<>(entries);
    }
}
