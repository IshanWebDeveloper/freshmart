package com.freshmart.billing;

import java.math.BigDecimal;

/** One labelled amount on the invoice, such as "Discount" and -939.00. */
public class K2635743_BillLine {

    private final String label;
    private final BigDecimal amount;

    public K2635743_BillLine(String label, BigDecimal amount) {
        this.label = label;
        this.amount = amount;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return label + " " + amount;
    }
}
