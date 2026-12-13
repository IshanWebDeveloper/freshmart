package com.freshmart.service;

import com.freshmart.billing.K2635743_BillComponent;
import com.freshmart.billing.impl.K2635743_DeliveryFeeDecorator;
import com.freshmart.billing.impl.K2635743_DiscountDecorator;
import com.freshmart.billing.impl.K2635743_ProductTotalBill;
import com.freshmart.billing.impl.K2635743_TaxDecorator;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_Invoice;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import com.freshmart.util.K2635743_OrderIdGenerator;

import java.time.Clock;
import java.time.LocalDateTime;

/** Works out the bill for an order and issues its invoice. */
public class K2635743_InvoiceService {

    private final K2635743_PricingStrategyRegistry pricing;
    private final K2635743_OrderIdGenerator invoiceIds;
    private final Clock clock;

    public K2635743_InvoiceService(K2635743_PricingStrategyRegistry pricing, K2635743_OrderIdGenerator invoiceIds,
                                   Clock clock) {
        this.pricing = pricing;
        this.invoiceIds = invoiceIds;
        this.clock = clock;
    }

    /**
     * Builds the decorator chain. The nesting is the bill order the brief requires:
     * product total, then discount, then delivery fee, then tax.
     */
    public K2635743_BillComponent calculateBill(K2635743_DeliveryOrder order) {
        K2635743_BillComponent bill = new K2635743_ProductTotalBill(order.getItems());
        bill = new K2635743_DiscountDecorator(bill, pricing);
        bill = new K2635743_DeliveryFeeDecorator(bill, pricing);
        bill = new K2635743_TaxDecorator(bill, pricing);
        return bill;
    }

    public K2635743_Invoice generateInvoice(K2635743_DeliveryOrder order) {
        return new K2635743_Invoice(invoiceIds.next(), order, calculateBill(order), LocalDateTime.now(clock));
    }
}
