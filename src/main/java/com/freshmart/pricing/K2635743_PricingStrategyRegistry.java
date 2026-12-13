package com.freshmart.pricing;

import com.freshmart.model.K2635743_ProductCategory;
import com.freshmart.pricing.impl.K2635743_DairyPricingStrategy;
import com.freshmart.pricing.impl.K2635743_FruitsPricingStrategy;
import com.freshmart.pricing.impl.K2635743_HouseholdEssentialsPricingStrategy;
import com.freshmart.pricing.impl.K2635743_VegetablesPricingStrategy;

import java.util.EnumMap;
import java.util.Map;

/**
 * Looks up the pricing strategy for a category. The keys are enum constants, so an EnumMap is used:
 * it stores the values in an array indexed by each category's ordinal, which makes a lookup a single
 * array access, and it always iterates in the order the categories are declared.
 */
public class K2635743_PricingStrategyRegistry {

    private final Map<K2635743_ProductCategory, K2635743_PricingStrategy> strategies =
            new EnumMap<>(K2635743_ProductCategory.class);

    public K2635743_PricingStrategyRegistry() {
    }

    /** A registry holding the four category strategies. */
    public static K2635743_PricingStrategyRegistry withDefaultStrategies() {
        K2635743_PricingStrategyRegistry registry = new K2635743_PricingStrategyRegistry();
        registry.register(new K2635743_VegetablesPricingStrategy());
        registry.register(new K2635743_FruitsPricingStrategy());
        registry.register(new K2635743_DairyPricingStrategy());
        registry.register(new K2635743_HouseholdEssentialsPricingStrategy());
        return registry;
    }

    /** Adds a strategy, replacing any earlier one for the same category. */
    public void register(K2635743_PricingStrategy strategy) {
        strategies.put(strategy.getCategory(), strategy);
    }

    public K2635743_PricingStrategy forCategory(K2635743_ProductCategory category) {
        K2635743_PricingStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new IllegalStateException("No pricing strategy registered for " + category);
        }
        return strategy;
    }
}
