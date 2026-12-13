package com.freshmart.service;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.exception.K2635743_ValidationException;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.model.K2635743_StockStatus;
import com.freshmart.repository.K2635743_InMemoryProductRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Product and stock management for the administrator, and browsing and searching for customers. */
public class K2635743_InventoryService {

    private final K2635743_InMemoryProductRepository products;

    public K2635743_InventoryService(K2635743_InMemoryProductRepository products) {
        this.products = products;
    }

    public void addProduct(K2635743_Product product) {
        if (products.existsById(product.getProductId())) {
            throw new K2635743_ValidationException("A product with ID " + product.getProductId() + " already exists");
        }
        products.save(product);
    }

    public K2635743_Product updateProduct(String productId, String name, BigDecimal unitPrice) {
        K2635743_Product product = findById(productId);
        product.update(name, unitPrice);
        return product;
    }

    /** Removing a product does not change past orders, because each order line keeps its own copy. */
    public void removeProduct(String productId) {
        if (!products.deleteById(productId)) {
            throw new K2635743_NotFoundException("No product with ID " + productId);
        }
    }

    public K2635743_Product updateStock(String productId, int quantity) {
        K2635743_Product product = findById(productId);
        product.setStockQuantity(quantity);
        return product;
    }

    public K2635743_Product updateStockStatus(String productId, K2635743_StockStatus status) {
        K2635743_Product product = findById(productId);
        product.setStockStatus(status);
        return product;
    }

    public boolean productExists(String productId) {
        return products.existsById(productId);
    }

    public K2635743_Product findById(String productId) {
        K2635743_Product product = products.findById(productId);
        if (product == null) {
            throw new K2635743_NotFoundException("No product with ID " + productId);
        }
        return product;
    }

    public List<K2635743_Product> browseByCategory(K2635743_ProductCategory category) {
        return products.findByCategory(category);
    }

    /** Finds products by exact product ID or by part of the name. An exact ID match is listed first. */
    public List<K2635743_Product> search(String term) {
        if (term == null || term.isBlank()) {
            throw new K2635743_ValidationException("Enter a product name or ID to search for");
        }
        List<K2635743_Product> result = new ArrayList<>();
        K2635743_Product byId = products.findById(term);
        if (byId != null) {
            result.add(byId);
        }
        for (K2635743_Product product : products.searchByName(term)) {
            if (product != byId) {
                result.add(product);
            }
        }
        return result;
    }
}
