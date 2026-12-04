package com.freshmart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Formats money as Sri Lankan rupees, for example {@code LKR 14,188.63} or {@code -LKR 120.00}. */
public final class K2635743_MoneyFormat {

    private static final String CURRENCY_PREFIX = "LKR ";

    private K2635743_MoneyFormat() {
    }

    public static String format(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        // %,.2f adds thousands separators and always shows two decimal places.
        String digits = String.format(Locale.US, "%,.2f", rounded.abs());
        if (rounded.signum() < 0) {
            return "-" + CURRENCY_PREFIX + digits;
        }
        return CURRENCY_PREFIX + digits;
    }
}
