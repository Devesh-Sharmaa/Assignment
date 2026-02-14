package com.example.inventory.service;

import com.example.inventory.entity.ProductBatch;
import com.example.inventory.factory.InventoryStrategyFactory;
import com.example.inventory.repository.ProductBatchRepository;
import com.example.inventory.strategy.InventoryUpdateStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductBatchRepository repository;

    @Mock
    private InventoryStrategyFactory strategyFactory;

    @Mock
    private InventoryUpdateStrategy strategy;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void getProductInventory_shouldReturnInventory() {
        ProductBatch batch = new ProductBatch(1L, 10L, 1001L, "Test Product", 50, LocalDate.now());
        when(repository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(List.of(batch));

        Map<String, Object> result = inventoryService.getProductInventory(1001L);

        assertEquals(1001L, result.get("productId"));
        assertEquals("Test Product", result.get("productName"));
        List<Map<String, Object>> batches = (List<Map<String, Object>>) result.get("batches");
        assertEquals(1, batches.size());
    }

    @Test
    void updateInventory_shouldCallStrategy() {
        ProductBatch batch = new ProductBatch(1L, 10L, 1001L, "Test Product", 50, LocalDate.now());
        when(repository.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(List.of(batch));
        when(strategyFactory.getStrategy()).thenReturn(strategy);
        when(strategy.updateInventory(anyList(), eq(20))).thenReturn(List.of(10L));

        List<Long> result = inventoryService.updateInventory(1001L, 20);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0));
        verify(strategy).updateInventory(anyList(), eq(20));
    }
}
