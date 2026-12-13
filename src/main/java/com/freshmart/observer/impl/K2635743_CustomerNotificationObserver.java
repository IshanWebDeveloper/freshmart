package com.freshmart.observer.impl;

import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.observer.K2635743_OrderStatusObserver;

/** Puts a message in the customer's inbox whenever one of their orders changes status (assumption A8). */
public class K2635743_CustomerNotificationObserver implements K2635743_OrderStatusObserver {

    @Override
    public void onStatusChanged(K2635743_DeliveryOrder order, String oldStatus, String newStatus) {
        order.getCustomer().addNotification(
                "Your order " + order.getOrderId() + " is now " + newStatus + " (was " + oldStatus + ").");
    }
}
