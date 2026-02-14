package com.example.inventory.controller;

import com.example.inventory.service.InventoryService;
import com.example.inventory.dto.InventoryUpdateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> getInventory(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getProductInventory(productId));
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateInventory(
            @Valid @RequestBody InventoryUpdateRequest request) {
        List<Long> batchIds = inventoryService.updateInventory(request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(Map.of("message", "Inventory updated successfully", "batchIds", batchIds));
    }
}
