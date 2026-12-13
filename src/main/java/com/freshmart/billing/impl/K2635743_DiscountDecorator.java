package com.freshmart.billing.impl;

import com.freshmart.billing.K2635743_BillComponent;
import com.freshmart.billing.K2635743_BillDecorator;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;

import java.math.BigDecimal;

/**
 * Takes each category's discount off its subtotal, but only when the whole order's product total
 * is strictly over LKR 10,000.00 (assumption A2). Must wrap the product total bill directly.
 */
public class K2635743_DiscountDecorator extends K2635743_BillDecorator {

    public static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("10000.00");

    private final boolean eligible;

    public K2635743_DiscountDecorator(K2635743_BillComponent wrapped, K2635743_PricingStrategyRegistry pricing) {
        super(wrapped, pricing);
        this.eligible = wrapped.total().compareTo(DISCOUNT_THRESHOLD) > 0;
    }

    public boolean isEligible() {
        return eligible;
    }

    @Override
    protected BigDecimal adjustment(K2635743_ProductCategory category, BigDecimal runningAmount) {
        if (!eligible) {
            return BigDecimal.ZERO;
        }
        return runningAmount.multiply(pricing.forCategory(category).getDiscountRate()).negate();
    }

    @Override
    protected String label() {
        return eligible ? "Discount" : "Discount (order not over LKR 10,000.00)";
    }
}
