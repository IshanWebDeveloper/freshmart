package com.freshmart.util;

/**
 * Hands out sequential identifiers such as ORD-0001 or INV-0001.
 * One generator is created per kind of identifier, each with its own prefix.
 */
public class K2635743_OrderIdGenerator {

    private static final String ID_FORMAT = "%s-%04d";

    private final String prefix;
    private int lastNumber;

    public K2635743_OrderIdGenerator(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("An identifier prefix is required");
        }
        this.prefix = prefix.trim();
    }

    public String next() {
        lastNumber++;
        return String.format(ID_FORMAT, prefix, lastNumber);
    }
}
