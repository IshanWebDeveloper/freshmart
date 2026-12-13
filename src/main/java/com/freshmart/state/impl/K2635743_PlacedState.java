package com.freshmart.state.impl;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.state.K2635743_OrderState;

/** The order has been placed and is waiting to be dispatched. It can still be cancelled. */
public class K2635743_PlacedState implements K2635743_OrderState {

    @Override
    public K2635743_OrderState dispatch(K2635743_DeliveryOrder order) {
        return new K2635743_OutForDeliveryState();
    }

    @Override
    public K2635743_OrderState deliver(K2635743_DeliveryOrder order) {
        throw new K2635743_OrderException(
                "Order " + order.getOrderId() + " has not been dispatched yet, so it cannot be marked delivered");
    }

    @Override
    public K2635743_OrderState cancel(K2635743_DeliveryOrder order) {
        return new K2635743_CancelledState();
    }

    @Override
    public String getStatusName() {
        return "Placed";
    }

    @Override
    public boolean isCancellable() {
        return true;
    }
}
