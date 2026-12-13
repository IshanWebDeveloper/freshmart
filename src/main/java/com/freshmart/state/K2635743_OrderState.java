package com.freshmart.state;

import com.freshmart.model.K2635743_DeliveryOrder;

/**
 * State pattern: one implementation per order status. Each state allows only the transitions that
 * make sense from it and throws {@code K2635743_OrderException} for the rest, so the lifecycle rules
 * live here instead of in if/else chains on a status field. Each move returns the next state.
 * <pre>
 *   Placed --dispatch--> Out for Delivery --deliver--> Delivered
 *     |
 *     +--cancel--> Cancelled      (cancelling is only allowed before dispatch)
 * </pre>
 */
public interface K2635743_OrderState {

    K2635743_OrderState dispatch(K2635743_DeliveryOrder order);

    K2635743_OrderState deliver(K2635743_DeliveryOrder order);

    K2635743_OrderState cancel(K2635743_DeliveryOrder order);

    String getStatusName();

    boolean isCancellable();
}
