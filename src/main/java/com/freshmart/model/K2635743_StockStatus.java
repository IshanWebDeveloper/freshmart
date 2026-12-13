package com.freshmart.model;

/** Stock status of a product. Only {@link #IN_STOCK} products can be ordered (assumption A4). */
public enum K2635743_StockStatus {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    private final String displayName;

    K2635743_StockStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** 0 is Out of Stock, 1 to the low-stock threshold is Low Stock, anything above is In Stock. */
    public static K2635743_StockStatus fromQuantity(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        if (quantity <= K2635743_Product.LOW_STOCK_THRESHOLD) {
            return LOW_STOCK;
        }
        return IN_STOCK;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
