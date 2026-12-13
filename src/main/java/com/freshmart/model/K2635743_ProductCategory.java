package com.freshmart.model;

/** The four product categories. Each has its own pricing rules (see the pricing package). */
public enum K2635743_ProductCategory {
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    DAIRY("Dairy"),
    HOUSEHOLD_ESSENTIALS("Household Essentials");

    private final String displayName;

    K2635743_ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
