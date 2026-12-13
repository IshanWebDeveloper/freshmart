package com.freshmart.billing.impl;

import com.freshmart.billing.K2635743_BillComponent;
import com.freshmart.billing.K2635743_BillDecorator;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;

import java.math.BigDecimal;

/** Adds the delivery fee of every category present in the order (assumption A1). */
public class K2635743_DeliveryFeeDecorator extends K2635743_BillDecorator {

    public K2635743_DeliveryFeeDecorator(K2635743_BillComponent wrapped, K2635743_PricingStrategyRegistry pricing) {
        super(wrapped, pricing);
    }

    @Override
    protected BigDecimal adjustment(K2635743_ProductCategory category, BigDecimal runningAmount) {
        return pricing.forCategory(category).getDeliveryFee();
    }

    @Override
    protected String label() {
        return "Delivery fee";
    }
}
