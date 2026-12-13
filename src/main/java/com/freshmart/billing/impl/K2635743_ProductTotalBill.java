package com.freshmart.billing.impl;

import com.freshmart.billing.K2635743_BillComponent;
import com.freshmart.billing.K2635743_BillDecorator;
import com.freshmart.billing.K2635743_BillLine;
import com.freshmart.model.K2635743_OrderItem;
import com.freshmart.model.K2635743_ProductCategory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Decorator pattern (concrete component): the undecorated bill, which is just the product total. */
public class K2635743_ProductTotalBill implements K2635743_BillComponent {

    private final List<K2635743_OrderItem> items;

    public K2635743_ProductTotalBill(List<K2635743_OrderItem> items) {
        this.items = new ArrayList<>(items);
    }

    /** Adds up the line totals of each category: the category subtotals, in category declaration order. */
    @Override
    public Map<K2635743_ProductCategory, BigDecimal> amountsByCategory() {
        Map<K2635743_ProductCategory, BigDecimal> subtotals = new EnumMap<>(K2635743_ProductCategory.class);
        for (K2635743_OrderItem item : items) {
            BigDecimal subtotal = subtotals.get(item.getCategory());
            if (subtotal == null) {
                subtotal = BigDecimal.ZERO;
            }
            subtotals.put(item.getCategory(), subtotal.add(item.getLineTotal()));
        }
        return subtotals;
    }

    @Override
    public BigDecimal total() {
        return K2635743_BillDecorator.sum(amountsByCategory());
    }

    @Override
    public List<K2635743_BillLine> lines() {
        List<K2635743_BillLine> lines = new ArrayList<>();
        lines.add(new K2635743_BillLine("Product total", total()));
        return lines;
    }
}
