package com.example.order.service;

import com.example.order.client.InventoryClient;
import com.example.order.entity.Order;
import com.example.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrder_shouldSucceed() {
        when(inventoryClient.getProductInventory(1001L)).thenReturn(Map.of("productName", "Test Product"));
        doReturn(List.of(10L, 11L)).when(inventoryClient).updateInventory(1001L, 5);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order order = i.getArgument(0);
            order.setOrderId(1L);
            return order;
        });

        Map<String, Object> result = orderService.placeOrder(1001L, 5);

        assertEquals(1L, result.get("orderId"));
        assertEquals("PLACED", result.get("status"));
        assertEquals(List.of(10L, 11L), result.get("reservedFromBatchIds"));
    }
}
