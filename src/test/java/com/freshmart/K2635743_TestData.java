package com.freshmart;

import com.freshmart.model.K2635743_Customer;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Shared fixtures for the unit tests: a fixed "now" and the products from the report's worked example. */
public final class K2635743_TestData {

    public static final ZoneId ZONE = ZoneId.of("Asia/Colombo");
    /** Tests run as if it were 2026-12-02 10:00 in Colombo. */
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 2);
    public static final Clock CLOCK = Clock.fixed(LocalDateTime.of(TODAY, java.time.LocalTime.of(10, 0))
            .atZone(ZONE).toInstant(), ZONE);

    private K2635743_TestData() {
    }

    public static K2635743_Customer customer() {
        return new K2635743_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 12, Galle Road, Colombo 03", "nimal@example.com");
    }

    public static K2635743_Product product(String id, String name, K2635743_ProductCategory category, String price, int stock) {
        return new K2635743_Product(id, name, category, new BigDecimal(price), stock);
    }

    public static K2635743_Product tomatoes() {
        return product("VEG-003", "Tomatoes 1kg", K2635743_ProductCategory.VEGETABLES, "1200.00", 25);
    }

    public static K2635743_Product mangoes() {
        return product("FRU-001", "Mangoes 1kg", K2635743_ProductCategory.FRUITS, "900.00", 30);
    }

    public static K2635743_Product milkPowder() {
        return product("DAI-001", "Milk powder 400g", K2635743_ProductCategory.DAIRY, "1650.00", 30);
    }

    public static K2635743_Product detergent() {
        return product("HOU-001", "Laundry detergent 4kg", K2635743_ProductCategory.HOUSEHOLD_ESSENTIALS, "4200.00", 15);
    }

    public static BigDecimal money(String value) {
        return new BigDecimal(value);
    }
}
