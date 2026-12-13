package com.freshmart.pricing;

import com.freshmart.model.K2635743_ProductCategory;
import org.junit.jupiter.api.Test;

import static com.freshmart.K2635743_TestData.money;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Each strategy returns the pricing rules of its category. */
class K2635743_PricingStrategyTest {

    private final K2635743_PricingStrategyRegistry registry = K2635743_PricingStrategyRegistry.withDefaultStrategies();

    private void assertRates(K2635743_ProductCategory category, String fee, String minimum, String discount, String tax) {
        K2635743_PricingStrategy strategy = registry.forCategory(category);
        assertEquals(category, strategy.getCategory());
        assertEquals(0, money(fee).compareTo(strategy.getDeliveryFee()));
        assertEquals(0, money(minimum).compareTo(strategy.getMinimumOrderValue()));
        assertEquals(0, money(discount).compareTo(strategy.getDiscountRate()));
        assertEquals(0, money(tax).compareTo(strategy.getTaxRate()));
    }

    @Test
    void vegetablesRates() {
        assertRates(K2635743_ProductCategory.VEGETABLES, "300", "2000", "0.05", "0.05");
    }

    @Test
    void fruitsRates() {
        assertRates(K2635743_ProductCategory.FRUITS, "350", "2500", "0.05", "0.05");
    }

    @Test
    void dairyRates() {
        assertRates(K2635743_ProductCategory.DAIRY, "400", "3000", "0.08", "0.08");
    }

    @Test
    void householdEssentialsRates() {
        assertRates(K2635743_ProductCategory.HOUSEHOLD_ESSENTIALS, "500", "4000", "0.10", "0.10");
    }

    @Test
    void emptyRegistryRejectsLookup() {
        K2635743_PricingStrategyRegistry empty = new K2635743_PricingStrategyRegistry();
        assertThrows(IllegalStateException.class, () -> empty.forCategory(K2635743_ProductCategory.DAIRY));
    }
}
