package com.freshmart.service;

import com.freshmart.exception.K2635743_NotFoundException;
import com.freshmart.exception.K2635743_ValidationException;
import com.freshmart.model.K2635743_Product;
import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.model.K2635743_StockStatus;
import com.freshmart.repository.K2635743_InMemoryProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.freshmart.K2635743_TestData.detergent;
import static com.freshmart.K2635743_TestData.mangoes;
import static com.freshmart.K2635743_TestData.money;
import static com.freshmart.K2635743_TestData.product;
import static com.freshmart.K2635743_TestData.tomatoes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Admin product and stock functions, and customer browsing and searching. */
class K2635743_InventoryServiceTest {

    private K2635743_InventoryService inventory;

    @BeforeEach
    void setUp() {
        inventory = new K2635743_InventoryService(new K2635743_InMemoryProductRepository());
        inventory.addProduct(tomatoes());
        inventory.addProduct(mangoes());
        inventory.addProduct(detergent());
    }

    @Test
    void duplicateProductIdIsRejected() {
        assertThrows(K2635743_ValidationException.class, () -> inventory.addProduct(tomatoes()));
    }

    @Test
    void productExistsIgnoresCase() {
        assertTrue(inventory.productExists("veg-003"));
        assertFalse(inventory.productExists("VEG-999"));
    }

    @Test
    void updateChangesNameAndPrice() {
        K2635743_Product updated = inventory.updateProduct("veg-003", "Tomatoes (local) 1kg", money("1150.50"));
        assertEquals("Tomatoes (local) 1kg", updated.getName());
        assertEquals(money("1150.50"), updated.getUnitPrice());
    }

    @Test
    void invalidPriceIsRejected() {
        assertThrows(K2635743_ValidationException.class, () -> inventory.updateProduct("VEG-003", "Tomatoes", money("0")));
        assertThrows(K2635743_ValidationException.class, () -> inventory.updateProduct("VEG-003", "Tomatoes", money("1.005")));
    }

    @Test
    void removeThenFindIsNotFound() {
        inventory.removeProduct("FRU-001");
        assertThrows(K2635743_NotFoundException.class, () -> inventory.findById("FRU-001"));
        assertThrows(K2635743_NotFoundException.class, () -> inventory.removeProduct("FRU-001"));
    }

    @Test
    void stockStatusFollowsQuantityAtTheBoundaries() {
        assertEquals(K2635743_StockStatus.OUT_OF_STOCK, inventory.updateStock("VEG-003", 0).getStockStatus());
        assertEquals(K2635743_StockStatus.LOW_STOCK, inventory.updateStock("VEG-003", 1).getStockStatus());
        assertEquals(K2635743_StockStatus.LOW_STOCK, inventory.updateStock("VEG-003", 5).getStockStatus());
        assertEquals(K2635743_StockStatus.IN_STOCK, inventory.updateStock("VEG-003", 6).getStockStatus());
    }

    @Test
    void negativeStockIsRejected() {
        assertThrows(K2635743_ValidationException.class, () -> inventory.updateStock("VEG-003", -1));
    }

    @Test
    void adminCanWithdrawAProductAndPutItBackOnSale() {
        assertEquals(K2635743_StockStatus.OUT_OF_STOCK,
                inventory.updateStockStatus("VEG-003", K2635743_StockStatus.OUT_OF_STOCK).getStockStatus());
        assertEquals(K2635743_StockStatus.IN_STOCK,
                inventory.updateStockStatus("VEG-003", K2635743_StockStatus.IN_STOCK).getStockStatus());
    }

    @Test
    void lowStockStatusIsRejectedWhenQuantityIsAboveTheThreshold() {
        assertThrows(K2635743_ValidationException.class,
                () -> inventory.updateStockStatus("VEG-003", K2635743_StockStatus.LOW_STOCK));
        assertEquals(K2635743_StockStatus.IN_STOCK, inventory.findById("VEG-003").getStockStatus());
    }

    @Test
    void inStockStatusIsRejectedWhenQuantityIsLowOrZero() {
        inventory.updateStock("VEG-003", 3);
        assertThrows(K2635743_ValidationException.class,
                () -> inventory.updateStockStatus("VEG-003", K2635743_StockStatus.IN_STOCK));
        inventory.updateStock("VEG-003", 0);
        assertThrows(K2635743_ValidationException.class,
                () -> inventory.updateStockStatus("VEG-003", K2635743_StockStatus.IN_STOCK));
    }

    @Test
    void browseByCategoryReturnsOnlyThatCategory() {
        inventory.addProduct(product("VEG-001", "Carrots 1kg", K2635743_ProductCategory.VEGETABLES, "450.00", 40));
        assertEquals(2, inventory.browseByCategory(K2635743_ProductCategory.VEGETABLES).size());
        assertEquals(1, inventory.browseByCategory(K2635743_ProductCategory.FRUITS).size());
        assertTrue(inventory.browseByCategory(K2635743_ProductCategory.DAIRY).isEmpty());
    }

    @Test
    void searchByIdIgnoresCase() {
        List<K2635743_Product> results = inventory.search("fru-001");
        assertEquals(1, results.size());
        assertEquals("FRU-001", results.get(0).getProductId());
    }

    @Test
    void searchByPartOfNameIgnoresCase() {
        assertEquals("VEG-003", inventory.search("TOMATO").get(0).getProductId());
    }

    @Test
    void searchWithNoMatchIsEmpty() {
        assertTrue(inventory.search("durian").isEmpty());
    }

    @Test
    void blankSearchIsRejected() {
        assertThrows(K2635743_ValidationException.class, () -> inventory.search("  "));
    }
}
