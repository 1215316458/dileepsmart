package com.ecommerce.dileepsmart.cart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

public class RecentlyViewedTracker implements Iterable<Long> {
    private static final int MAX_SIZE = 10;
    private final LinkedHashSet<Long> viewedProducts = new LinkedHashSet<>();

    public void addProduct(Long productId) {
        viewedProducts.remove(productId);
        if (viewedProducts.size() >= MAX_SIZE) {
            Iterator<Long> it = viewedProducts.iterator();
            it.next();
            it.remove();
        }
        viewedProducts.add(productId);
    }

    public List<Long> getRecentlyViewed() {
        List<Long> list = new ArrayList<>(viewedProducts);
        Collections.reverse(list);
        return Collections.unmodifiableList(list);
    }

    public int size() {
        return viewedProducts.size();
    }

    public void clear() {
        viewedProducts.clear();
    }

    // Custom reverse iterator — most recent first
    @Override
    public Iterator<Long> iterator() {
        List<Long> reversed = new ArrayList<>(viewedProducts);
        Collections.reverse(reversed);
        return new Iterator<Long>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < reversed.size();
            }

            @Override
            public Long next() {
                return reversed.get(index++);
            }
        };
    }
}
