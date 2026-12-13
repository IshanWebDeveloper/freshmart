package com.freshmart.observer;

import com.freshmart.model.K2635743_DeliveryOrder;

/**
 * Observer pattern: anything that wants to hear about order status changes implements this and is
 * attached to the order. The order does not need to know what each observer does with the news.
 */
public interface K2635743_OrderStatusObserver {

    void onStatusChanged(K2635743_DeliveryOrder order, String oldStatus, String newStatus);
}
