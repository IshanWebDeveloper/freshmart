package com.freshmart.billing.impl;

import com.freshmart.billing.K2635743_BillComponent;
import com.freshmart.billing.K2635743_BillDecorator;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;

import java.math.BigDecimal;

/** Charges each category's tax rate on its running amount: subtotal - discount + delivery fee (assumption A1). */
public class K2635743_TaxDecorator extends K2635743_BillDecorator {

    public K2635743_TaxDecorator(K2635743_BillComponent wrapped, K2635743_PricingStrategyRegistry pricing) {
        super(wrapped, pricing);
    }

    @Override
    protected BigDecimal adjustment(K2635743_ProductCategory category, BigDecimal runningAmount) {
        return runningAmount.multiply(pricing.forCategory(category).getTaxRate());
    }

    @Override
    protected String label() {
        return "Tax";
    }
}
