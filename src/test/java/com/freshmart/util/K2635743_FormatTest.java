package com.freshmart.util;

import com.freshmart.exception.K2635743_ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.freshmart.K2635743_TestData.money;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class K2635743_FormatTest {

    @Test
    void moneyIsFormattedWithGroupingAndTwoDecimals() {
        assertEquals("LKR 14,188.63", K2635743_MoneyFormat.format(money("14188.63")));
        assertEquals("LKR 0.00", K2635743_MoneyFormat.format(money("0")));
        assertEquals("-LKR 939.00", K2635743_MoneyFormat.format(money("-939")));
        assertEquals("LKR 0.01", K2635743_MoneyFormat.format(money("0.005")));
    }

    @Test
    void datesRoundTrip() {
        LocalDate date = LocalDate.of(2026, 12, 15);
        assertEquals(date, K2635743_DateFormat.parse(K2635743_DateFormat.format(date)));
    }

    @Test
    void impossibleOrBadlyFormattedDatesAreRejected() {
        assertThrows(K2635743_ValidationException.class, () -> K2635743_DateFormat.parse("2026-02-30"));
        assertThrows(K2635743_ValidationException.class, () -> K2635743_DateFormat.parse("15/12/2026"));
        assertThrows(K2635743_ValidationException.class, () -> K2635743_DateFormat.parse(""));
    }

    @Test
    void idsAreSequentialAndPadded() {
        K2635743_OrderIdGenerator ids = new K2635743_OrderIdGenerator("ORD");
        assertEquals("ORD-0001", ids.next());
        assertEquals("ORD-0002", ids.next());
    }
}
