package com.freshmart.model;

import com.freshmart.observer.K2635743_OrderStatusObserver;
import com.freshmart.state.K2635743_OrderState;
import com.freshmart.state.impl.K2635743_PlacedState;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A customer's delivery order.
 * <p>
 * State pattern (context): the order delegates dispatch, deliver and cancel to its current
 * {@link K2635743_OrderState}, which decides whether the change is allowed and what comes next.
 * <p>
 * Observer pattern (subject): every status change is announced to the attached
 * {@link K2635743_OrderStatusObserver}s.
 * <p>
 * Orders are created only by {@code K2635743_OrderBuilder}, which checks the order rules first.
 */
public class K2635743_DeliveryOrder {

    private final String orderId;
    private final K2635743_Customer customer;
    private final List<K2635743_OrderItem> items;
    private final LocalDate deliveryDate;
    private final K2635743_DeliveryTimeSlot timeSlot;
    private final LocalDateTime placedAt;
    private K2635743_OrderState state;
    private final List<K2635743_OrderStatusObserver> observers = new ArrayList<>();

    public K2635743_DeliveryOrder(String orderId, K2635743_Customer customer, List<K2635743_OrderItem> items,
                                  LocalDate deliveryDate, K2635743_DeliveryTimeSlot timeSlot, LocalDateTime placedAt) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.placedAt = placedAt;
        this.state = new K2635743_PlacedState();
    }

    public String getOrderId() {
        return orderId;
    }

    public K2635743_Customer getCustomer() {
        return customer;
    }

    public List<K2635743_OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public K2635743_DeliveryTimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public String getStatusName() {
        return state.getStatusName();
    }

    public boolean isCancellable() {
        return state.isCancellable();
    }

    public void dispatch() {
        changeState(state.dispatch(this));
    }

    public void deliver() {
        changeState(state.deliver(this));
    }

    public void cancel() {
        changeState(state.cancel(this));
    }

    /**
     * Applies the next state that the current state object returned. Private, so no other class
     * can move an order without going through the transition rules in the state classes.
     */
    private void changeState(K2635743_OrderState next) {
        String oldStatus = state.getStatusName();
        state = next;
        notifyObservers(oldStatus);
    }

    public void attach(K2635743_OrderStatusObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(K2635743_OrderStatusObserver observer) {
        observers.remove(observer);
    }

    /**
     * Tells every attached observer the order's status has changed from oldStatus to the current one.
     * Called by changeState, and once by OrderService when a new order is placed (old status "New").
     * <p>
     * Each observer is called inside its own try/catch. The change has already happened, so one
     * failing observer must not stop the others hearing about it, or make the caller think the
     * change itself failed. The failure is reported on the error stream instead.
     */
    public void notifyObservers(String oldStatus) {
        String newStatus = state.getStatusName();
        for (K2635743_OrderStatusObserver observer : observers) {
            try {
                observer.onStatusChanged(this, oldStatus, newStatus);
            } catch (RuntimeException e) {
                System.err.println("Warning: " + observer.getClass().getSimpleName() + " could not record "
                        + orderId + " " + oldStatus + " -> " + newStatus + ": " + e.getMessage());
            }
        }
    }

    @Override
    public String toString() {
        return orderId + " (" + getStatusName() + ")";
    }
}
