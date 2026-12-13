package com.freshmart.model;

import com.freshmart.billing.K2635743_BillComponent;
import com.freshmart.billing.K2635743_BillLine;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** The invoice for one order: customer details, the items, and the bill worked out by the decorator chain. */
public class K2635743_Invoice {

    private final String invoiceNumber;
    private final K2635743_DeliveryOrder order;
    private final K2635743_BillComponent bill;
    private final LocalDateTime issuedAt;

    public K2635743_Invoice(String invoiceNumber, K2635743_DeliveryOrder order, K2635743_BillComponent bill,
                            LocalDateTime issuedAt) {
        this.invoiceNumber = invoiceNumber;
        this.order = order;
        this.bill = bill;
        this.issuedAt = issuedAt;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public K2635743_DeliveryOrder getOrder() {
        return order;
    }

    public K2635743_Customer getCustomer() {
        return order.getCustomer();
    }

    public List<K2635743_OrderItem> getItems() {
        return order.getItems();
    }

    /** Product total, discount, delivery fee and tax, in the order they were applied. */
    public List<K2635743_BillLine> getBillLines() {
        return bill.lines();
    }

    public BigDecimal getFinalPayable() {
        return bill.total();
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }
}
