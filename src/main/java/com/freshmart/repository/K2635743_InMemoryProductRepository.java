package com.freshmart.repository;

import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;

import java.util.ArrayList;
import java.util.List;

/** Products kept in memory in an ArrayList, in the order they were added. */
public class K2635743_InMemoryProductRepository {

    private final List<K2635743_Product> products = new ArrayList<>();

    /** Adds the product, or replaces the stored product with the same ID. */
    public void save(K2635743_Product product) {
        int index = indexOf(product.getProductId());
        if (index >= 0) {
            products.set(index, product);
        } else {
            products.add(product);
        }
    }

    /** The product with this ID (ignoring case), or null if there is none. */
    public K2635743_Product findById(String productId) {
        int index = indexOf(productId);
        if (index < 0) {
            return null;
        }
        return products.get(index);
    }

    public List<K2635743_Product> findAll() {
        return new ArrayList<>(products);
    }

    public boolean existsById(String productId) {
        return indexOf(productId) >= 0;
    }

    /** @return true if a product was removed */
    public boolean deleteById(String productId) {
        int index = indexOf(productId);
        if (index < 0) {
            return false;
        }
        products.remove(index);
        return true;
    }

    public List<K2635743_Product> findByCategory(K2635743_ProductCategory category) {
        List<K2635743_Product> result = new ArrayList<>();
        for (K2635743_Product product : products) {
            if (product.getCategory() == category) {
                result.add(product);
            }
        }
        return result;
    }

    /** Products whose name contains the term, ignoring case. */
    public List<K2635743_Product> searchByName(String term) {
        List<K2635743_Product> result = new ArrayList<>();
        String needle = term.trim().toLowerCase();
        for (K2635743_Product product : products) {
            if (product.getName().toLowerCase().contains(needle)) {
                result.add(product);
            }
        }
        return result;
    }

    /** Linear search for the product's position, or -1 if it is not stored. */
    private int indexOf(String productId) {
        if (productId == null) {
            return -1;
        }
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getProductId().equalsIgnoreCase(productId.trim())) {
                return i;
            }
        }
        return -1;
    }
}
