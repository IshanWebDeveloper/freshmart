package com.freshmart.billing;

import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Decorator pattern (abstract decorator): wraps a bill and applies one more adjustment to each
 * category's running amount. Subclasses say only what the adjustment is and what to call it;
 * the order of wrapping fixes the order of the bill steps:
 * product total, then discount, then delivery fee, then tax.
 */
public abstract class K2635743_BillDecorator implements K2635743_BillComponent {

    protected final K2635743_BillComponent wrapped;
    protected final K2635743_PricingStrategyRegistry pricing;

    protected K2635743_BillDecorator(K2635743_BillComponent wrapped, K2635743_PricingStrategyRegistry pricing) {
        this.wrapped = wrapped;
        this.pricing = pricing;
    }

    /** Each category's amount from the wrapped bill, plus this layer's adjustment (EnumMap keeps category order). */
    @Override
    public Map<K2635743_ProductCategory, BigDecimal> amountsByCategory() {
        Map<K2635743_ProductCategory, BigDecimal> before = wrapped.amountsByCategory();
        Map<K2635743_ProductCategory, BigDecimal> after = new EnumMap<>(K2635743_ProductCategory.class);
        for (K2635743_ProductCategory category : before.keySet()) {
            BigDecimal running = before.get(category);
            after.put(category, running.add(roundedAdjustment(category, running)));
        }
        return after;
    }

    @Override
    public BigDecimal total() {
        return sum(amountsByCategory());
    }

    /** The wrapped bill's lines, plus one line for this layer. */
    @Override
    public List<K2635743_BillLine> lines() {
        Map<K2635743_ProductCategory, BigDecimal> before = wrapped.amountsByCategory();
        BigDecimal layerTotal = BigDecimal.ZERO.setScale(2);
        for (K2635743_ProductCategory category : before.keySet()) {
            layerTotal = layerTotal.add(roundedAdjustment(category, before.get(category)));
        }
        List<K2635743_BillLine> lines = wrapped.lines();
        lines.add(new K2635743_BillLine(label(), layerTotal));
        return lines;
    }

    /** The amount this layer adds to a category (negative for a discount), before rounding. */
    protected abstract BigDecimal adjustment(K2635743_ProductCategory category, BigDecimal runningAmount);

    /** The invoice label for this layer. */
    protected abstract String label();

    /** Each category's adjustment is rounded to cents on its own, half up. */
    private BigDecimal roundedAdjustment(K2635743_ProductCategory category, BigDecimal runningAmount) {
        return adjustment(category, runningAmount).setScale(2, RoundingMode.HALF_UP);
    }

    /** Adds up per-category amounts. Public because ProductTotalBill (billing.impl) uses it too. */
    public static BigDecimal sum(Map<K2635743_ProductCategory, BigDecimal> amounts) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (BigDecimal amount : amounts.values()) {
            total = total.add(amount);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
