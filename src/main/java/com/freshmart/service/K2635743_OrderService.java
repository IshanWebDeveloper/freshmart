package com.freshmart.service;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_Invoice;
import com.freshmart.model.K2635743_OrderItem;
import com.freshmart.observer.K2635743_OrderStatusObserver;
import com.freshmart.order.K2635743_OrderBuilder;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import com.freshmart.repository.K2635743_InMemoryOrderRepository;
import com.freshmart.util.K2635743_OrderIdGenerator;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Placing, tracking, dispatching, delivering and cancelling delivery orders.
 * <p>
 * Orders waiting to go out are kept in a first-in, first-out dispatch queue, a LinkedList used as a
 * Queue: a new order joins at the back ({@code offer}) and the administrator always dispatches the
 * oldest one from the front ({@code poll}). Both ends of a LinkedList are reached in one step.
 */
public class K2635743_OrderService {

    /** The "old status" reported to observers when a brand-new order is placed. */
    public static final String NEW_ORDER_STATUS = "New";

    private final K2635743_InMemoryOrderRepository orders;
    private final K2635743_InvoiceService invoiceService;
    private final K2635743_PricingStrategyRegistry pricing;
    private final K2635743_OrderIdGenerator idGenerator;
    private final Clock clock;
    private final List<K2635743_OrderStatusObserver> observers;
    private final Queue<K2635743_DeliveryOrder> dispatchQueue = new LinkedList<>();

    public K2635743_OrderService(K2635743_InMemoryOrderRepository orders, K2635743_InvoiceService invoiceService,
                                 K2635743_PricingStrategyRegistry pricing, K2635743_OrderIdGenerator idGenerator,
                                 Clock clock, List<K2635743_OrderStatusObserver> observers) {
        this.orders = orders;
        this.invoiceService = invoiceService;
        this.pricing = pricing;
        this.idGenerator = idGenerator;
        this.clock = clock;
        this.observers = new ArrayList<>(observers);
    }

    /** Starts a new order for the customer. Add items, a date and a slot, then pass it to {@link #placeOrder}. */
    public K2635743_OrderBuilder newOrder(K2635743_Customer customer) {
        return new K2635743_OrderBuilder(clock, pricing, idGenerator).forCustomer(customer);
    }

    /**
     * The main algorithm: validate and build the order, take the stock, store the order, add it to the
     * back of the dispatch queue, attach the observers and notify them, then calculate the bill and issue the invoice.
     */
    public K2635743_Invoice placeOrder(K2635743_OrderBuilder builder) {
        K2635743_DeliveryOrder order = builder.build();
        for (K2635743_OrderItem item : order.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        orders.save(order);
        dispatchQueue.offer(order);
        for (K2635743_OrderStatusObserver observer : observers) {
            order.attach(observer);
        }
        // Placing is a status change too: tell the customer and the audit log the order is now Placed.
        order.notifyObservers(NEW_ORDER_STATUS);
        return invoiceService.generateInvoice(order);
    }

    public List<K2635743_DeliveryOrder> getOrderHistory(String nic) {
        return orders.findByCustomer(nic);
    }

    /**
     * Cancels one of the customer's own orders and puts the stock back (assumption A5).
     * The order's state decides whether cancelling is still allowed.
     */
    public K2635743_DeliveryOrder cancelOrder(String nic, String orderId) {
        K2635743_DeliveryOrder order = findById(orderId);
        if (!order.getCustomer().getNic().equals(nic)) {
            // Same message as a missing order, so customers cannot look up other people's orders.
            throw new K2635743_NotFoundException("No order with ID " + orderId);
        }
        order.cancel();
        dispatchQueue.remove(order);
        for (K2635743_OrderItem item : order.getItems()) {
            item.getProduct().restoreStock(item.getQuantity());
        }
        return order;
    }

    /** Dispatches the order that has waited longest: the one at the front of the queue. */
    public K2635743_DeliveryOrder dispatchNextOrder() {
        K2635743_DeliveryOrder order = dispatchQueue.peek();
        if (order == null) {
            throw new K2635743_OrderException("There are no orders waiting to be dispatched");
        }
        order.dispatch();
        dispatchQueue.poll();
        return order;
    }

    /** The orders waiting to be dispatched, the next one first. */
    public List<K2635743_DeliveryOrder> getDispatchQueue() {
        return new ArrayList<>(dispatchQueue);
    }

    public K2635743_DeliveryOrder deliverOrder(String orderId) {
        K2635743_DeliveryOrder order = findById(orderId);
        order.deliver();
        return order;
    }

    public K2635743_DeliveryOrder findById(String orderId) {
        K2635743_DeliveryOrder order = orders.findById(orderId);
        if (order == null) {
            throw new K2635743_NotFoundException("No order with ID " + orderId);
        }
        return order;
    }

    public List<K2635743_DeliveryOrder> listOrders() {
        return orders.findAll();
    }

    /** All orders whose status has this name, for example "Placed". */
    public List<K2635743_DeliveryOrder> listOrdersWithStatus(String statusName) {
        List<K2635743_DeliveryOrder> result = new ArrayList<>();
        for (K2635743_DeliveryOrder order : orders.findAll()) {
            if (order.getStatusName().equals(statusName)) {
                result.add(order);
            }
        }
        return result;
    }
}
