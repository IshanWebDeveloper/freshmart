package com.freshmart.billing;

import com.freshmart.model.K2635743_ProductCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Decorator pattern (component): a bill, or a bill with one more charge applied on top.
 * The amounts are kept per category because each category has its own rates (assumption A1).
 */
public interface K2635743_BillComponent {

    /** The running amount for each category present in the order, after every layer so far. */
    Map<K2635743_ProductCategory, BigDecimal> amountsByCategory();

    /** The sum of {@link #amountsByCategory()}: what the customer would pay at this point. */
    BigDecimal total();

    /** One line per layer (product total, discount, delivery fee, tax), oldest layer first. */
    List<K2635743_BillLine> lines();
}
