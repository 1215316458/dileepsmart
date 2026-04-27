package com.ecommerce.productservice.config;

import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActuatorTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private DatabaseHealthIndicator healthIndicator;

    @InjectMocks
    private InventoryEndpoint inventoryEndpoint;

    // ========== HEALTH INDICATOR ==========

    @Test
    void health_shouldReturnUpWhenDbReachable() {
        when(productRepository.count()).thenReturn(5L);

        Health health = healthIndicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails().get("productCount")).isEqualTo(5L);
        assertThat(health.getDetails().get("database")).isEqualTo("reachable");
    }

    @Test
    void health_shouldReturnDownWhenDbUnreachable() {
        when(productRepository.count()).thenThrow(new RuntimeException("Connection refused"));

        Health health = healthIndicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails().get("database")).isEqualTo("unreachable");
    }

    // ========== INVENTORY ENDPOINT ==========

    @Test
    void inventory_shouldReturnTotalAndLowStock() {
        when(productRepository.count()).thenReturn(10L);
        when(productRepository.findLowStock(10)).thenReturn(List.of());

        Map<String, Object> result = inventoryEndpoint.inventory();

        assertThat(result.get("totalProducts")).isEqualTo(10L);
        assertThat(result.get("lowStockProducts")).isEqualTo(0);
    }
}
