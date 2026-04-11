package com.ecommerce.dileepsmart.cart;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecentlyViewedTrackerTest {

    private RecentlyViewedTracker tracker;

    @Before
    public void setUp() {
        tracker = new RecentlyViewedTracker();
    }

    @Test
    public void testAddProduct() {
        tracker.addProduct(1L);
        assertEquals(1, tracker.size());
    }

    @Test
    public void testNoDuplicates() {
        tracker.addProduct(1L);
        tracker.addProduct(1L);
        assertEquals(1, tracker.size());
    }

    @Test
    public void testRecentlyViewedOrderMostRecentFirst() {
        tracker.addProduct(1L);
        tracker.addProduct(2L);
        tracker.addProduct(3L);
        List<Long> viewed = tracker.getRecentlyViewed();
        assertEquals(Long.valueOf(3L), viewed.get(0));
        assertEquals(Long.valueOf(2L), viewed.get(1));
        assertEquals(Long.valueOf(1L), viewed.get(2));
    }

    @Test
    public void testReAddMovesToEnd() {
        tracker.addProduct(1L);
        tracker.addProduct(2L);
        tracker.addProduct(3L);
        tracker.addProduct(1L); // re-view product 1
        List<Long> viewed = tracker.getRecentlyViewed();
        assertEquals(Long.valueOf(1L), viewed.get(0)); // most recent
        assertEquals(Long.valueOf(3L), viewed.get(1));
        assertEquals(Long.valueOf(2L), viewed.get(2));
    }

    @Test
    public void testMaxSize10() {
        for (long i = 1; i <= 12; i++) {
            tracker.addProduct(i);
        }
        assertEquals(10, tracker.size());
    }

    @Test
    public void testOldestRemovedWhenExceedsMax() {
        for (long i = 1; i <= 11; i++) {
            tracker.addProduct(i);
        }
        // Product 1 (oldest) should be removed
        List<Long> viewed = tracker.getRecentlyViewed();
        assertFalse(viewed.contains(1L));
        assertEquals(Long.valueOf(11L), viewed.get(0)); // most recent
    }

    @Test
    public void testClear() {
        tracker.addProduct(1L);
        tracker.addProduct(2L);
        tracker.clear();
        assertEquals(0, tracker.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetRecentlyViewedReturnsUnmodifiableList() {
        tracker.addProduct(1L);
        tracker.getRecentlyViewed().add(999L);
    }

    @Test
    public void testEmptyTracker() {
        List<Long> viewed = tracker.getRecentlyViewed();
        assertEquals(0, viewed.size());
    }

    @Test
    public void testCustomIteratorReversesOrder() {
        tracker.addProduct(1L);
        tracker.addProduct(2L);
        tracker.addProduct(3L);
        List<Long> result = new ArrayList<>();
        for (Long id : tracker) {
            result.add(id);
        }
        assertEquals(Long.valueOf(3L), result.get(0));
        assertEquals(Long.valueOf(2L), result.get(1));
        assertEquals(Long.valueOf(1L), result.get(2));
    }

    @Test
    public void testExactly10Items() {
        for (long i = 1; i <= 10; i++) {
            tracker.addProduct(i);
        }
        assertEquals(10, tracker.size());
        List<Long> viewed = tracker.getRecentlyViewed();
        assertEquals(Long.valueOf(10L), viewed.get(0));
        assertEquals(Long.valueOf(1L), viewed.get(9));
    }
}
