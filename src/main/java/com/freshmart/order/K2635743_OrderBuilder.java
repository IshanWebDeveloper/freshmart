package com.freshmart.order;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_DeliveryTimeSlot;
import com.freshmart.model.K2635743_OrderItem;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategy;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import com.freshmart.util.K2635743_MoneyFormat;
import com.freshmart.util.K2635743_OrderIdGenerator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder pattern: collects an order one part at a time (customer, items, delivery date, time slot)
 * and only creates a {@link K2635743_DeliveryOrder} when {@link #build()} has checked every order rule.
 * An order that breaks a rule is never created, so no half-valid order can exist.
 * <p>
 * Obtain one from {@code K2635743_OrderService.newOrder(customer)}.
 */
public class K2635743_OrderBuilder {

    private K2635743_Customer customer;
    private final List<K2635743_OrderItem> items = new ArrayList<>();
    private LocalDate deliveryDate;
    private K2635743_DeliveryTimeSlot timeSlot;
    private final Clock clock;
    private final K2635743_PricingStrategyRegistry pricing;
    private final K2635743_OrderIdGenerator idGenerator;
    /** Set once build() succeeds, so one builder can only ever produce one order. */
    private boolean built;

    public K2635743_OrderBuilder(Clock clock, K2635743_PricingStrategyRegistry pricing,
                                 K2635743_OrderIdGenerator idGenerator) {
        this.clock = clock;
        this.pricing = pricing;
        this.idGenerator = idGenerator;
    }

    public K2635743_OrderBuilder forCustomer(K2635743_Customer customer) {
        this.customer = customer;
        return this;
    }

    /** Adds a product, or more of a product already in the order. Checks stock straight away. */
    public K2635743_OrderBuilder addItem(K2635743_Product product, int quantity) {
        if (product == null) {
            throw new K2635743_OrderException("Choose a product to add");
        }
        if (quantity <= 0) {
            throw new K2635743_OrderException("Quantity must be at least 1");
        }
        int index = findItem(product.getProductId());
        int combined = quantity;
        if (index >= 0) {
            combined = combined + items.get(index).getQuantity();
        }
        checkItem(product, combined);
        K2635743_OrderItem item = new K2635743_OrderItem(product, combined);
        if (index >= 0) {
            items.set(index, item);
        } else {
            items.add(item);
        }
        return this;
    }

    /**
     * Sets the delivery date, rejecting today or any earlier date straight away. The date is checked
     * before it is stored, so a rejected date never replaces one that was already accepted.
     */
    public K2635743_OrderBuilder deliveryDate(LocalDate date) {
        checkDeliveryDate(date);
        this.deliveryDate = date;
        return this;
    }

    /** Sets the time slot; like deliveryDate, it is checked before it is stored. */
    public K2635743_OrderBuilder timeSlot(K2635743_DeliveryTimeSlot slot) {
        checkTimeSlot(slot);
        this.timeSlot = slot;
        return this;
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }

    /**
     * Checks every rule, in the same order as the flow chart, then creates the order in the Placed state.
     *
     * A builder makes one order only: once build() has succeeded, calling it again is rejected.
     * A build() that fails does not count, so the customer can fix the order and try again.
     *
     * @throws K2635743_OrderException naming the first rule that failed
     */
    public K2635743_DeliveryOrder build() {
        if (built) {
            throw new K2635743_OrderException("This order has already been placed. Start a new order instead.");
        }
        if (customer == null) {
            throw new K2635743_OrderException("An order needs a registered customer");
        }
        checkHasItems();
        // Stock may have changed since an item was added, and the date may have become today,
        // so the earlier checks are run again here.
        for (K2635743_OrderItem item : items) {
            checkItem(item.getProduct(), item.getQuantity());
        }
        checkDeliveryDate(deliveryDate);
        checkTimeSlot(timeSlot);
        checkCategoryMinimums();
        built = true;
        return new K2635743_DeliveryOrder(idGenerator.next(), customer, items, deliveryDate, timeSlot,
                LocalDateTime.now(clock));
    }

    /** The position of the product in the order, or -1 if it has not been added. */
    private int findItem(String productId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProductId().equals(productId)) {
                return i;
            }
        }
        return -1;
    }

    private void checkItem(K2635743_Product product, int quantity) {
        if (!product.isInStock()) {
            throw new K2635743_OrderException(product.getName() + " is " + product.getStockStatus().getDisplayName()
                    + " and cannot be ordered. Only In Stock products can be ordered");
        }
        if (quantity > product.getStockQuantity()) {
            throw new K2635743_OrderException("Only " + product.getStockQuantity() + " of " + product.getName()
                    + " in stock, but the order asks for " + quantity);
        }
    }

    private void checkHasItems() {
        if (items.isEmpty()) {
            throw new K2635743_OrderException("An order must contain at least one product");
        }
    }

    private void checkDeliveryDate(LocalDate date) {
        if (date == null) {
            throw new K2635743_OrderException("A delivery date is required");
        }
        LocalDate today = LocalDate.now(clock);
        if (!date.isAfter(today)) {
            throw new K2635743_OrderException("Same-day or past delivery is not available. The earliest delivery date is "
                    + today.plusDays(1));
        }
    }

    private void checkTimeSlot(K2635743_DeliveryTimeSlot slot) {
        if (slot == null) {
            throw new K2635743_OrderException("A delivery time slot is required");
        }
    }

    /** Each category in the order must reach that category's minimum order value (assumption A3). */
    private void checkCategoryMinimums() {
        for (K2635743_ProductCategory category : K2635743_ProductCategory.values()) {
            BigDecimal subtotal = BigDecimal.ZERO;
            for (K2635743_OrderItem item : items) {
                if (item.getCategory() == category) {
                    subtotal = subtotal.add(item.getLineTotal());
                }
            }
            if (subtotal.signum() == 0) {
                continue; // this category is not in the order
            }
            K2635743_PricingStrategy strategy = pricing.forCategory(category);
            if (subtotal.compareTo(strategy.getMinimumOrderValue()) < 0) {
                throw new K2635743_OrderException(category.getDisplayName() + " subtotal "
                        + K2635743_MoneyFormat.format(subtotal) + " is below the minimum order value of "
                        + K2635743_MoneyFormat.format(strategy.getMinimumOrderValue()) + " for that category");
            }
        }
    }
}
