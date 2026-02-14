package com.example.inventory.strategy;

import com.example.inventory.entity.ProductBatch;
import java.util.List;

public interface InventoryUpdateStrategy {
    List<Long> updateInventory(List<ProductBatch> batches, int quantityToDeduct);
}
