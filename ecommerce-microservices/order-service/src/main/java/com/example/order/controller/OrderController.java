package com.example.order.controller;

import com.example.order.service.OrderService;
import com.example.order.dto.OrderRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(
            @Valid @RequestBody OrderRequest request) {
        Map<String, Object> result = orderService.placeOrder(request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(result);
    }
}
