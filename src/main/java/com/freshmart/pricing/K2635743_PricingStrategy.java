package com.freshmart.pricing;

import com.freshmart.model.K2635743_ProductCategory;

import java.math.BigDecimal;

/**
 * Strategy pattern: the pricing rules of one product category (delivery fee,
 * minimum order, discount and tax rates).
 * Order validation and billing ask the strategy for a rate instead of switching
 * on the category,
 * so a new category or a rate change touches one class only.
 * Rates are fractions, for example 0.05 for 5%.
 */
public interface K2635743_PricingStrategy {

    K2635743_ProductCategory getCategory();

    BigDecimal getDeliveryFee();

    BigDecimal getMinimumOrderValue();

    BigDecimal getDiscountRate();

    BigDecimal getTaxRate();
}
