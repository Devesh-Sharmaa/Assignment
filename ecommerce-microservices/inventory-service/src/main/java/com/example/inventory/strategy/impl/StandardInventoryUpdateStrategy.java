package com.example.inventory.strategy.impl;

import com.example.inventory.entity.ProductBatch;
import com.example.inventory.repository.ProductBatchRepository;
import com.example.inventory.strategy.InventoryUpdateStrategy;
import com.example.inventory.exception.InsufficientStockException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StandardInventoryUpdateStrategy implements InventoryUpdateStrategy {

    private final ProductBatchRepository repository;

    public StandardInventoryUpdateStrategy(ProductBatchRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Long> updateInventory(List<ProductBatch> batches, int quantityToDeduct) {
        int remainingToDeduct = quantityToDeduct;
        List<Long> affectedBatchIds = new ArrayList<>();

        for (ProductBatch batch : batches) {
            if (remainingToDeduct <= 0)
                break;

            int available = batch.getQuantity();
            if (available > 0) {
                int toTake = Math.min(available, remainingToDeduct);
                batch.setQuantity(available - toTake);
                remainingToDeduct -= toTake;
                repository.save(batch);
                affectedBatchIds.add(batch.getBatchId());
            }
        }

        if (remainingToDeduct > 0) {
            throw new InsufficientStockException("Insufficient inventory to fulfill order");
        }
        return affectedBatchIds;
    }
}
