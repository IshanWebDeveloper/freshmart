package com.freshmart.billing;

import com.freshmart.billing.impl.K2635743_DeliveryFeeDecorator;
import com.freshmart.billing.impl.K2635743_DiscountDecorator;
import com.freshmart.billing.impl.K2635743_ProductTotalBill;
import com.freshmart.billing.impl.K2635743_TaxDecorator;
import com.freshmart.model.K2635743_OrderItem;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.freshmart.K2635743_TestData.detergent;
import static com.freshmart.K2635743_TestData.mangoes;
import static com.freshmart.K2635743_TestData.milkPowder;
import static com.freshmart.K2635743_TestData.money;
import static com.freshmart.K2635743_TestData.product;
import static com.freshmart.K2635743_TestData.tomatoes;
import static com.freshmart.model.K2635743_ProductCategory.DAIRY;
import static com.freshmart.model.K2635743_ProductCategory.FRUITS;
import static com.freshmart.model.K2635743_ProductCategory.HOUSEHOLD_ESSENTIALS;
import static com.freshmart.model.K2635743_ProductCategory.VEGETABLES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Decorator chain: product total, then discount, then delivery fee, then tax. */
class K2635743_BillingTest {

    private final K2635743_PricingStrategyRegistry pricing = K2635743_PricingStrategyRegistry.withDefaultStrategies();

    private K2635743_BillComponent fullBill(List<K2635743_OrderItem> items) {
        K2635743_BillComponent bill = new K2635743_ProductTotalBill(items);
        bill = new K2635743_DiscountDecorator(bill, pricing);
        bill = new K2635743_DeliveryFeeDecorator(bill, pricing);
        bill = new K2635743_TaxDecorator(bill, pricing);
        return bill;
    }

    private List<K2635743_OrderItem> items(K2635743_OrderItem... items) {
        List<K2635743_OrderItem> list = new ArrayList<>();
        for (K2635743_OrderItem item : items) {
            list.add(item);
        }
        return list;
    }

    private List<K2635743_OrderItem> workedExampleItems() {
        return items(new K2635743_OrderItem(tomatoes(), 2), new K2635743_OrderItem(mangoes(), 3),
                new K2635743_OrderItem(milkPowder(), 2), new K2635743_OrderItem(detergent(), 1));
    }

    @Test
    void workedExampleGivesTheVerifiedPerCategoryTotals() {
        Map<K2635743_ProductCategory, BigDecimal> totals = fullBill(workedExampleItems()).amountsByCategory();

        assertEquals(money("2709.00"), totals.get(VEGETABLES));
        assertEquals(money("3060.75"), totals.get(FRUITS));
        assertEquals(money("3710.88"), totals.get(DAIRY));
        assertEquals(money("4708.00"), totals.get(HOUSEHOLD_ESSENTIALS));
    }

    @Test
    void workedExampleFinalPayableIs14188_63() {
        assertEquals(money("14188.63"), fullBill(workedExampleItems()).total());
    }

    @Test
    void workedExampleBillLinesAreInTheRequiredOrder() {
        List<K2635743_BillLine> lines = fullBill(workedExampleItems()).lines();

        assertEquals(4, lines.size());
        assertEquals("Product total", lines.get(0).getLabel());
        assertEquals(money("12600.00"), lines.get(0).getAmount());
        assertEquals("Discount", lines.get(1).getLabel());
        assertEquals(money("-939.00"), lines.get(1).getAmount());
        assertEquals("Delivery fee", lines.get(2).getLabel());
        assertEquals(money("1550.00"), lines.get(2).getAmount());
        assertEquals("Tax", lines.get(3).getLabel());
        assertEquals(money("977.63"), lines.get(3).getAmount());
    }

    @Test
    void productTotalOfExactly10000GetsNoDiscount() {
        List<K2635743_OrderItem> items = items(new K2635743_OrderItem(product("V1", "Veg", VEGETABLES, "10000.00", 10), 1));
        K2635743_DiscountDecorator discount = new K2635743_DiscountDecorator(new K2635743_ProductTotalBill(items), pricing);

        assertFalse(discount.isEligible());
        assertEquals(money("10815.00"), fullBill(items).total());
    }

    @Test
    void productTotalOneCentOver10000GetsTheDiscount() {
        List<K2635743_OrderItem> items = items(new K2635743_OrderItem(product("V1", "Veg", VEGETABLES, "10000.01", 10), 1));
        K2635743_DiscountDecorator discount = new K2635743_DiscountDecorator(new K2635743_ProductTotalBill(items), pricing);

        assertTrue(discount.isEligible());
        assertEquals(money("10290.01"), fullBill(items).total());
    }

    @Test
    void smallOrderPaysFeeAndTaxButNoDiscount() {
        // Vegetables 2 x 1,200 = 2,400: no discount, + 300 fee = 2,700, + 5% tax 135 = 2,835.
        K2635743_BillComponent bill = fullBill(items(new K2635743_OrderItem(tomatoes(), 2)));

        assertEquals(money("2835.00"), bill.total());
        assertEquals(money("0.00"), bill.lines().get(1).getAmount());
    }

    @Test
    void discountIsDecidedOnTheWholeOrderNotOneCategory() {
        // Each category alone is under 10,000, but together they are over, so every category is discounted.
        K2635743_DiscountDecorator bill =
                new K2635743_DiscountDecorator(new K2635743_ProductTotalBill(workedExampleItems()), pricing);

        assertTrue(bill.isEligible());
        assertEquals(money("2280.00"), bill.amountsByCategory().get(VEGETABLES));
        assertEquals(money("3036.00"), bill.amountsByCategory().get(DAIRY));
    }

    @Test
    void deliveryFeeIsChargedOncePerCategoryNotPerItem() {
        List<K2635743_OrderItem> items = items(new K2635743_OrderItem(tomatoes(), 1),
                new K2635743_OrderItem(product("VEG-001", "Carrots", VEGETABLES, "450.00", 40), 3));
        K2635743_BillComponent withFee = new K2635743_DeliveryFeeDecorator(new K2635743_ProductTotalBill(items), pricing);

        assertEquals(money("2850.00"), withFee.total());
    }
}
