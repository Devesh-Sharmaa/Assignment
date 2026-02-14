package com.example.order.service;

import com.example.order.client.InventoryClient;
import com.example.order.entity.Order;
import com.example.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public Map<String, Object> placeOrder(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        Map<String, Object> inventory = inventoryClient.getProductInventory(productId);
        String productName = (String) inventory.get("productName");

        List<?> reservedBatchIds;
        reservedBatchIds = inventoryClient.updateInventory(productId, quantity);

        Order order = new Order();
        order.setProductId(productId);
        order.setProductName(productName);
        order.setQuantity(quantity);
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

        Order savedOrder = orderRepository.save(order);

        return Map.of(
                "orderId", savedOrder.getOrderId(),
                "productId", savedOrder.getProductId(),
                "productName", savedOrder.getProductName(),
                "quantity", savedOrder.getQuantity(),
                "status", savedOrder.getStatus(),
                "reservedFromBatchIds", reservedBatchIds,
                "message", "Order placed. Inventory reserved.");
    }
}
