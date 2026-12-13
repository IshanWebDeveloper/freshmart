package com.freshmart.state.impl;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.state.K2635743_OrderState;

/** Final state: the order was cancelled before dispatch. No further change is allowed. */
public class K2635743_CancelledState implements K2635743_OrderState {

    @Override
    public K2635743_OrderState dispatch(K2635743_DeliveryOrder order) {
        throw new K2635743_OrderException("Order " + order.getOrderId() + " was cancelled and cannot be dispatched");
    }

    @Override
    public K2635743_OrderState deliver(K2635743_DeliveryOrder order) {
        throw new K2635743_OrderException("Order " + order.getOrderId() + " was cancelled and cannot be delivered");
    }

    @Override
    public K2635743_OrderState cancel(K2635743_DeliveryOrder order) {
        throw new K2635743_OrderException("Order " + order.getOrderId() + " is already cancelled");
    }

    @Override
    public String getStatusName() {
        return "Cancelled";
    }

    @Override
    public boolean isCancellable() {
        return false;
    }
}
