package com.ecommerce.dileepsmart.cart;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.patterns.PricingStrategy;

public class ShoppingCart {
    private Map<Long, CartItem> cartMap = new HashMap<>();

    public void addItem(Product product, int quantity) {
        cartMap.merge(product.getId(), new CartItem(product, quantity),
                (existingItem, newItem) -> new CartItem(product,
                        existingItem.getQuantity() + newItem.getQuantity()));
    }
    
    public void removeItem(Long productId) {
        cartMap.remove(productId);
    }

    public void updateQuantity(Long productId, int quantity) {
        if (quantity <= 0) {
            removeItem(productId);
        } else {
            cartMap.computeIfPresent(productId, (id, item) -> new CartItem(item.getProduct(), quantity));
        }
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(cartMap.values()));
    }

    public void clear() {
        cartMap.clear();
    }

    public BigDecimal getTotalAmount(PricingStrategy pricingStrategy) {
        return cartMap.values().stream().reduce(BigDecimal.ZERO,
                (subtotal, item) -> subtotal.add(pricingStrategy.calculatePrice(item.getProduct(), item.getQuantity())),
                BigDecimal::add);
    }

}
