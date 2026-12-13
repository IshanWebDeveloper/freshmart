package com.freshmart.repository;

import com.freshmart.model.K2635743_DeliveryOrder;

import java.util.ArrayList;
import java.util.List;

/** Orders kept in memory in an ArrayList, in the order they were placed. */
public class K2635743_InMemoryOrderRepository {

    private final List<K2635743_DeliveryOrder> orders = new ArrayList<>();

    /** Adds the order, or replaces the stored order with the same ID. */
    public void save(K2635743_DeliveryOrder order) {
        int index = indexOf(order.getOrderId());
        if (index >= 0) {
            orders.set(index, order);
        } else {
            orders.add(order);
        }
    }

    /** The order with this ID (ignoring case), or null if there is none. */
    public K2635743_DeliveryOrder findById(String orderId) {
        int index = indexOf(orderId);
        if (index < 0) {
            return null;
        }
        return orders.get(index);
    }

    public List<K2635743_DeliveryOrder> findAll() {
        return new ArrayList<>(orders);
    }

    public boolean existsById(String orderId) {
        return indexOf(orderId) >= 0;
    }

    /** @return true if an order was removed */
    public boolean deleteById(String orderId) {
        int index = indexOf(orderId);
        if (index < 0) {
            return false;
        }
        orders.remove(index);
        return true;
    }

    /** One customer's orders, oldest first. */
    public List<K2635743_DeliveryOrder> findByCustomer(String nic) {
        List<K2635743_DeliveryOrder> result = new ArrayList<>();
        for (K2635743_DeliveryOrder order : orders) {
            if (order.getCustomer().getNic().equals(nic)) {
                result.add(order);
            }
        }
        return result;
    }

    private int indexOf(String orderId) {
        if (orderId == null) {
            return -1;
        }
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equalsIgnoreCase(orderId.trim())) {
                return i;
            }
        }
        return -1;
    }
}
