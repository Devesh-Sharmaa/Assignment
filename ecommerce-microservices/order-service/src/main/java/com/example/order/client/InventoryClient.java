package com.example.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@Component
public class InventoryClient {

    private final RestTemplate restTemplate;

    @Value("${inventory.service.url:http://localhost:8081/inventory}")
    private String inventoryServiceUrl;

    public InventoryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, Object> getProductInventory(Long productId) {
        String url = inventoryServiceUrl + "/" + productId;
        return restTemplate.getForObject(url, Map.class);
    }

    public List<?> updateInventory(Long productId, int quantity) {
        String url = inventoryServiceUrl + "/update";
        Map<String, Object> request = new HashMap<>();
        request.put("productId", productId);
        request.put("quantity", quantity);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        if (response.getBody() != null && response.getBody().containsKey("batchIds")) {
            return (List<?>) response.getBody().get("batchIds");
        }
        return List.of();
    }
}
