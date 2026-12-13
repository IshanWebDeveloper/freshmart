package com.freshmart.model;

import com.freshmart.exception.K2635743_ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One line of an order. It copies the product's name, category and price when the order is placed,
 * so the order history stays correct if the product is edited or removed later (assumption A10).
 * It also keeps a link to the product itself, so stock can be taken and put back.
 */
public class K2635743_OrderItem {

    private final K2635743_Product product;
    private final String productId;
    private final String productName;
    private final K2635743_ProductCategory category;
    private final BigDecimal unitPrice;
    private final int quantity;

    public K2635743_OrderItem(K2635743_Product product, int quantity) {
        if (product == null) {
            throw new K2635743_ValidationException("Product is required");
        }
        if (quantity <= 0) {
            throw new K2635743_ValidationException("Quantity must be at least 1");
        }
        this.product = product;
        this.productId = product.getProductId();
        this.productName = product.getName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
    }

    public K2635743_Product getProduct() {
        return product;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public K2635743_ProductCategory getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return quantity + " x " + productName;
    }
}
