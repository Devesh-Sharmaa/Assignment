package com.example.inventory.service;

import com.example.inventory.entity.ProductBatch;
import com.example.inventory.factory.InventoryStrategyFactory;
import com.example.inventory.repository.ProductBatchRepository;
import com.example.inventory.strategy.InventoryUpdateStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final ProductBatchRepository repository;
    private final InventoryStrategyFactory strategyFactory;

    public InventoryService(ProductBatchRepository repository, InventoryStrategyFactory strategyFactory) {
        this.repository = repository;
        this.strategyFactory = strategyFactory;
    }

    public Map<String, Object> getProductInventory(Long productId) {
        List<ProductBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);

        if (batches.isEmpty()) {
            throw new com.example.inventory.exception.ProductNotFoundException(
                    "Product with ID " + productId + " not found");
        }
        String productName = batches.get(0).getProductName();

        Map<String, Object> response = new HashMap<>();
        response.put("productId", productId);
        response.put("productName", productName);

        List<Map<String, Object>> batchList = batches.stream().map(batch -> {
            Map<String, Object> batchMap = new HashMap<>();
            batchMap.put("batchId", batch.getBatchId());
            batchMap.put("quantity", batch.getQuantity());
            batchMap.put("expiryDate", batch.getExpiryDate());
            return batchMap;
        }).collect(Collectors.toList());

        response.put("batches", batchList);
        return response;
    }

    @Transactional
    public List<Long> updateInventory(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        List<ProductBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);

        int totalAvailable = batches.stream().mapToInt(ProductBatch::getQuantity).sum();
        if (totalAvailable < quantity) {
            throw new com.example.inventory.exception.InsufficientStockException(
                    "Insufficient inventory for product " + productId);
        }

        InventoryUpdateStrategy strategy = strategyFactory.getStrategy();
        return strategy.updateInventory(batches, quantity);
    }
}
