package com.freshmart.model;

import com.freshmart.exception.K2635743_OrderException;
import com.freshmart.exception.K2635743_ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** A product in the FreshMart catalogue, identified by its product ID. */
public class K2635743_Product {

    /** Quantities from 1 up to this value are Low Stock. */
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final String productId;
    private String name;
    private final K2635743_ProductCategory category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private K2635743_StockStatus stockStatus;

    public K2635743_Product(String productId, String name, K2635743_ProductCategory category,
                            BigDecimal unitPrice, int stockQuantity) {
        if (productId == null || productId.isBlank()) {
            throw new K2635743_ValidationException("Product ID is required");
        }
        if (category == null) {
            throw new K2635743_ValidationException("Category is required");
        }
        this.productId = productId.trim().toUpperCase();
        this.category = category;
        this.name = checkName(name);
        this.unitPrice = checkPrice(unitPrice);
        setStockQuantity(stockQuantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public K2635743_ProductCategory getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public K2635743_StockStatus getStockStatus() {
        return stockStatus;
    }

    public boolean isInStock() {
        return stockStatus == K2635743_StockStatus.IN_STOCK;
    }

    public void update(String name, BigDecimal unitPrice) {
        String newName = checkName(name);
        BigDecimal newPrice = checkPrice(unitPrice);
        this.name = newName;
        this.unitPrice = newPrice;
    }

    /** Sets the quantity and recalculates the status from it. */
    public void setStockQuantity(int quantity) {
        if (quantity < 0) {
            throw new K2635743_ValidationException("Stock quantity cannot be negative");
        }
        this.stockQuantity = quantity;
        this.stockStatus = K2635743_StockStatus.fromQuantity(quantity);
    }

    /**
     * Lets the administrator mark a product Out of Stock at any quantity, for example to hold back stock that has
     * spoiled. Any other status must match the quantity.
     */
    public void setStockStatus(K2635743_StockStatus status) {
        if (status == null) {
            throw new K2635743_ValidationException("Stock status is required");
        }
        K2635743_StockStatus matching = K2635743_StockStatus.fromQuantity(stockQuantity);
        if (status != K2635743_StockStatus.OUT_OF_STOCK && status != matching) {
            String allowed = matching.getDisplayName();
            if (matching != K2635743_StockStatus.OUT_OF_STOCK) {
                allowed = allowed + " or " + K2635743_StockStatus.OUT_OF_STOCK.getDisplayName();
            }
            throw new K2635743_ValidationException(name + " has " + stockQuantity
                    + " in stock, so its status can only be " + allowed);
        }
        this.stockStatus = status;
    }

    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new K2635743_ValidationException("Quantity must be at least 1");
        }
        if (quantity > stockQuantity) {
            throw new K2635743_OrderException("Only " + stockQuantity + " of " + name + " left in stock");
        }
        setStockQuantity(stockQuantity - quantity);
    }

    public void restoreStock(int quantity) {
        if (quantity <= 0) {
            throw new K2635743_ValidationException("Quantity must be at least 1");
        }
        setStockQuantity(stockQuantity + quantity);
    }

    private static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new K2635743_ValidationException("Product name is required");
        }
        return name.trim();
    }

    private static BigDecimal checkPrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new K2635743_ValidationException("Unit price must be greater than zero");
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new K2635743_ValidationException("Unit price can have at most 2 decimal places");
        }
        return price.setScale(2, RoundingMode.UNNECESSARY);
    }

    @Override
    public String toString() {
        return productId + " " + name;
    }
}
