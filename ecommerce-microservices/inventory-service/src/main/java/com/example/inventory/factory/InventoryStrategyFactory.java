package com.example.inventory.factory;

import com.example.inventory.strategy.InventoryUpdateStrategy;
import com.example.inventory.strategy.impl.StandardInventoryUpdateStrategy;
import org.springframework.stereotype.Component;

@Component
public class InventoryStrategyFactory {

    private final StandardInventoryUpdateStrategy standardStrategy;

    public InventoryStrategyFactory(StandardInventoryUpdateStrategy standardStrategy) {
        this.standardStrategy = standardStrategy;
    }

    public InventoryUpdateStrategy getStrategy() {
        return standardStrategy;
    }
}
