package com.freshmart.state.impl;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.state.K2635743_OrderState;

/** The order has left the store. It can only be delivered now; cancelling is too late. */
public class K2635743_OutForDeliveryState implements K2635743_OrderState {

    @Override
    public K2635743_OrderState dispatch(K2635743_DeliveryOrder order) {
        throw new K2635743_OrderException("Order " + order.getOrderId() + " is already out for delivery");
    }

    @Override
    public K2635743_OrderState deliver(K2635743_DeliveryOrder order) {
        return new K2635743_DeliveredState();
    }

    @Override
    public K2635743_OrderState cancel(K2635743_DeliveryOrder order) {
        throw new K2635743_OrderException(
                "Order " + order.getOrderId() + " is out for delivery and can no longer be cancelled");
    }

    @Override
    public String getStatusName() {
        return "Out for Delivery";
    }

    @Override
    public boolean isCancellable() {
        return false;
    }
}
