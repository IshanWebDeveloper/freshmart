package com.freshmart.pricing.impl;

import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategy;

import java.math.BigDecimal;

/** Household Essentials: delivery LKR 500, minimum LKR 4,000, discount 10%, tax 10%. */
public class K2635743_HouseholdEssentialsPricingStrategy implements K2635743_PricingStrategy {

    private static final BigDecimal DELIVERY_FEE = new BigDecimal("500.00");
    private static final BigDecimal MINIMUM_ORDER_VALUE = new BigDecimal("4000.00");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    @Override
    public K2635743_ProductCategory getCategory() {
        return K2635743_ProductCategory.HOUSEHOLD_ESSENTIALS;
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
