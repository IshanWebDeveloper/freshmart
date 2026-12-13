package com.freshmart.pricing.impl;

import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategy;

import java.math.BigDecimal;

/** Dairy: delivery LKR 400, minimum LKR 3,000, discount 8%, tax 8%. */
public class K2635743_DairyPricingStrategy implements K2635743_PricingStrategy {

    private static final BigDecimal DELIVERY_FEE = new BigDecimal("400.00");
    private static final BigDecimal MINIMUM_ORDER_VALUE = new BigDecimal("3000.00");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.08");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    @Override
    public K2635743_ProductCategory getCategory() {
        return K2635743_ProductCategory.DAIRY;
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return DELIVERY_FEE;
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return MINIMUM_ORDER_VALUE;
    }

    @Override
    public BigDecimal getDiscountRate() {
        return DISCOUNT_RATE;
    }

    @Override
    public BigDecimal getTaxRate() {
        return TAX_RATE;
    }
}
