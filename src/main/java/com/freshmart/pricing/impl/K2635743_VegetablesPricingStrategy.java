package com.freshmart.pricing.impl;

import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategy;

import java.math.BigDecimal;

/** Vegetables: delivery LKR 300, minimum LKR 2,000, discount 5%, tax 5%. */
public class K2635743_VegetablesPricingStrategy implements K2635743_PricingStrategy {

    private static final BigDecimal DELIVERY_FEE = new BigDecimal("300.00");
    private static final BigDecimal MINIMUM_ORDER_VALUE = new BigDecimal("2000.00");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.05");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    @Override
    public K2635743_ProductCategory getCategory() {
        return K2635743_ProductCategory.VEGETABLES;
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
