package com.freshmart.order;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.model.K2635743_DeliveryOrder;
import com.freshmart.model.K2635743_DeliveryTimeSlot;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.model.K2635743_StockStatus;
import com.freshmart.pricing.K2635743_PricingStrategyRegistry;
import com.freshmart.util.K2635743_OrderIdGenerator;
import org.junit.jupiter.api.Test;

import static com.freshmart.K2635743_TestData.CLOCK;
import static com.freshmart.K2635743_TestData.TODAY;
import static com.freshmart.K2635743_TestData.customer;
import static com.freshmart.K2635743_TestData.detergent;
import static com.freshmart.K2635743_TestData.product;
import static com.freshmart.K2635743_TestData.tomatoes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Builder: every order rule from the brief, with normal, boundary and invalid cases. */
class K2635743_OrderBuilderTest {

    private K2635743_OrderBuilder builder() {
        return new K2635743_OrderBuilder(CLOCK, K2635743_PricingStrategyRegistry.withDefaultStrategies(),
                new K2635743_OrderIdGenerator("ORD")).forCustomer(customer());
    }

    private K2635743_OrderBuilder validBuilder() {
        return builder().addItem(tomatoes(), 2).deliveryDate(TODAY.plusDays(1)).timeSlot(K2635743_DeliveryTimeSlot.MORNING);
    }

    private void assertRejected(K2635743_OrderBuilder builder, String messagePart) {
        K2635743_OrderException e = assertThrows(K2635743_OrderException.class, builder::build);
        assertTrue(e.getMessage().contains(messagePart), e.getMessage());
    }

    @Test
    void validOrderIsBuiltInPlacedState() {
        K2635743_DeliveryOrder order = validBuilder().build();

        assertEquals("ORD-0001", order.getOrderId());
        assertEquals("Placed", order.getStatusName());
        assertEquals(1, order.getItems().size());
        assertEquals(2, order.getItems().get(0).getQuantity());
    }

    @Test
    void addingTheSameProductTwiceMergesTheQuantity() {
        K2635743_DeliveryOrder order = validBuilder().addItem(tomatoes(), 1).build();

        assertEquals(1, order.getItems().size());
        assertEquals(3, order.getItems().get(0).getQuantity());
    }

    @Test
    void orderWithoutProductsIsRejected() {
        assertRejected(builder().deliveryDate(TODAY.plusDays(1)).timeSlot(K2635743_DeliveryTimeSlot.EVENING),
                "at least one product");
    }

    private void assertDateRejected(java.time.LocalDate date, String messagePart) {
        K2635743_OrderException e = assertThrows(K2635743_OrderException.class, () -> builder().deliveryDate(date));
        assertTrue(e.getMessage().contains(messagePart), e.getMessage());
    }

    @Test
    void sameDayDeliveryIsRejected() {
        assertDateRejected(TODAY, "Same-day");
    }

    @Test
    void pastDeliveryDateIsRejected() {
        assertDateRejected(TODAY.minusDays(1), "Same-day or past");
    }

    @Test
    void tomorrowIsTheEarliestAcceptedDate() {
        assertEquals(TODAY.plusDays(1), validBuilder().deliveryDate(TODAY.plusDays(1)).build().getDeliveryDate());
    }

    @Test
    void missingDeliveryDateIsRejected() {
        assertDateRejected(null, "delivery date is required");
        assertRejected(builder().addItem(tomatoes(), 2).timeSlot(K2635743_DeliveryTimeSlot.MORNING), "delivery date is required");
    }

    @Test
    void missingTimeSlotIsRejected() {
        assertThrows(K2635743_OrderException.class, () -> builder().timeSlot(null));
        assertRejected(builder().addItem(tomatoes(), 2).deliveryDate(TODAY.plusDays(1)), "time slot is required");
    }

    @Test
    void rejectedDateDoesNotReplaceTheAcceptedOne() {
        K2635743_OrderBuilder builder = validBuilder().deliveryDate(TODAY.plusDays(3));
        assertThrows(K2635743_OrderException.class, () -> builder.deliveryDate(TODAY));
        assertEquals(TODAY.plusDays(3), builder.build().getDeliveryDate());
    }

    @Test
    void rejectedDateLeavesNoDateBehind() {
        K2635743_OrderBuilder builder = builder().addItem(tomatoes(), 2).timeSlot(K2635743_DeliveryTimeSlot.MORNING);
        assertThrows(K2635743_OrderException.class, () -> builder.deliveryDate(TODAY));
        // The same-day date was never stored, so build() still reports the date as missing.
        assertRejected(builder, "delivery date is required");
    }

    @Test
    void rejectedTimeSlotDoesNotReplaceTheAcceptedOne() {
        K2635743_OrderBuilder builder = validBuilder().timeSlot(K2635743_DeliveryTimeSlot.EVENING);
        assertThrows(K2635743_OrderException.class, () -> builder.timeSlot(null));
        assertEquals(K2635743_DeliveryTimeSlot.EVENING, builder.build().getTimeSlot());
    }

    @Test
    void hasItemsReportsWhetherAnythingWasAdded() {
        assertTrue(!builder().hasItems());
        assertTrue(builder().addItem(tomatoes(), 1).hasItems());
    }

    @Test
    void lowStockProductCannotBeAdded() {
        K2635743_Product lowStock = product("VEG-004", "Green chillies", K2635743_ProductCategory.VEGETABLES, "2500.00", 4);
        assertEquals(K2635743_StockStatus.LOW_STOCK, lowStock.getStockStatus());
        assertThrows(K2635743_OrderException.class, () -> builder().addItem(lowStock, 1));
    }

    @Test
    void outOfStockProductCannotBeAdded() {
        K2635743_Product none = product("VEG-005", "Pumpkin", K2635743_ProductCategory.VEGETABLES, "2500.00", 0);
        assertThrows(K2635743_OrderException.class, () -> builder().addItem(none, 1));
    }

    @Test
    void productMarkedOutOfStockByAdminCannotBeAdded() {
        K2635743_Product held = tomatoes();
        held.setStockStatus(K2635743_StockStatus.OUT_OF_STOCK);
        assertThrows(K2635743_OrderException.class, () -> builder().addItem(held, 2));
    }

    @Test
    void quantityAboveStockIsRejected() {
        assertThrows(K2635743_OrderException.class, () -> builder().addItem(tomatoes(), 26));
    }

    @Test
    void quantityEqualToStockIsAccepted() {
        assertEquals(25, validBuilder().addItem(tomatoes(), 23).build().getItems().get(0).getQuantity());
    }

    @Test
    void zeroQuantityIsRejected() {
        assertThrows(K2635743_OrderException.class, () -> builder().addItem(tomatoes(), 0));
    }

    @Test
    void stockThatRunsOutAfterAddingIsCaughtAtBuild() {
        K2635743_Product tomatoes = tomatoes();
        K2635743_OrderBuilder builder = builder().addItem(tomatoes, 2).deliveryDate(TODAY.plusDays(1))
                .timeSlot(K2635743_DeliveryTimeSlot.MORNING);
        tomatoes.setStockQuantity(3);
        assertRejected(builder, "Low Stock");
    }

    @Test
    void categoryBelowItsMinimumIsRejected() {
        // Vegetables 1 x 1,200 is below the 2,000 minimum.
        assertRejected(builder().addItem(tomatoes(), 1).deliveryDate(TODAY.plusDays(1))
                .timeSlot(K2635743_DeliveryTimeSlot.MORNING), "below the minimum");
    }

    @Test
    void categoryExactlyAtItsMinimumIsAccepted() {
        K2635743_Product exact = product("VEG-009", "Veg box", K2635743_ProductCategory.VEGETABLES, "1000.00", 20);
        K2635743_DeliveryOrder order = builder().addItem(exact, 2).deliveryDate(TODAY.plusDays(1))
                .timeSlot(K2635743_DeliveryTimeSlot.AFTERNOON).build();
        assertEquals("Placed", order.getStatusName());
    }

    @Test
    void everyCategoryInTheOrderMustReachItsOwnMinimum() {
        // Vegetables pass (2,400) but Household Essentials 1 x 650 is below 4,000.
        K2635743_Product dishwash = product("HOU-002", "Dishwash", K2635743_ProductCategory.HOUSEHOLD_ESSENTIALS, "650.00", 30);
        assertRejected(validBuilder().addItem(dishwash, 1), "Household Essentials");
    }

    @Test
    void mixedOrderMeetingEveryMinimumIsAccepted() {
        assertEquals(2, validBuilder().addItem(detergent(), 1).build().getItems().size());
    }

    @Test
    void builderCannotBuildTwice() {
        K2635743_OrderBuilder builder = validBuilder();
        builder.build();
        assertRejected(builder, "already been placed");
    }

    @Test
    void failedBuildCanBeFixedAndRetried() {
        // Vegetables 1 x 1,200 is below the 2,000 minimum; adding one more brings it to 2,400.
        K2635743_OrderBuilder builder = builder().addItem(tomatoes(), 1)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2635743_DeliveryTimeSlot.MORNING);
        assertRejected(builder, "minimum");
        builder.addItem(tomatoes(), 1);
        assertEquals("Placed", builder.build().getStatusName());
    }

    @Test
    void orderIdIsOnlyUsedWhenTheOrderIsBuilt() {
        K2635743_OrderIdGenerator ids = new K2635743_OrderIdGenerator("ORD");
        K2635743_PricingStrategyRegistry registry = K2635743_PricingStrategyRegistry.withDefaultStrategies();
        K2635743_OrderBuilder failing = new K2635743_OrderBuilder(CLOCK, registry, ids).forCustomer(customer());
        assertThrows(K2635743_OrderException.class, failing::build);
        K2635743_OrderBuilder ok = new K2635743_OrderBuilder(CLOCK, registry, ids).forCustomer(customer()).addItem(tomatoes(), 2)
                .deliveryDate(TODAY.plusDays(2)).timeSlot(K2635743_DeliveryTimeSlot.EVENING);
        assertEquals("ORD-0001", ok.build().getOrderId());
    }
}
