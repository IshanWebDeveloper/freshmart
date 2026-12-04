package com.freshmart.util;

import com.freshmart.exception.K2635743_ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Reads and writes dates as yyyy-MM-dd, for example 2026-12-15. */
public final class K2635743_DateFormat {

    public static final String DISPLAY_PATTERN = "yyyy-MM-dd";

    private K2635743_DateFormat() {
    }

    public static String format(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.toString();
    }

    /** Rejects badly formed dates and impossible ones such as 2026-02-30. */
    public static LocalDate parse(String text) {
        if (text == null || text.isBlank()) {
            throw new K2635743_ValidationException("Enter a date as " + DISPLAY_PATTERN);
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new K2635743_ValidationException(
                    "'" + text.trim() + "' is not a valid date. Use " + DISPLAY_PATTERN + ", for example 2026-12-15");
        }
    }
}
