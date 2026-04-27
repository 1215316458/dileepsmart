package com.ecommerce.productservice.config;

import com.ecommerce.productservice.repository.ProductRepository;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Endpoint(id = "inventory")
public class InventoryEndpoint {

    private final ProductRepository productRepository;

    public InventoryEndpoint(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @ReadOperation
    public Map<String, Object> inventory() {
        Map<String, Object> info = new HashMap<>();
        info.put("totalProducts", productRepository.count());
        info.put("lowStockProducts", productRepository.findLowStock(10).size());
        return info;
    }
}
