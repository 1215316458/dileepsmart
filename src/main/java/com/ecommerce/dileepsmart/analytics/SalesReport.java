package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.util.Map;

public class SalesReport {
    private BigDecimal totalRevenue;
    private int orderCount;
    private BigDecimal averageOrderValue;
    private Map<Long, Integer> topProducts;

    public SalesReport(BigDecimal totalRevenue, int orderCount, BigDecimal averageOrderValue,
            Map<Long, Integer> topProducts) {
        this.totalRevenue = totalRevenue;
        this.orderCount = orderCount;
        this.averageOrderValue = averageOrderValue;
        this.topProducts = topProducts;
    }
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    public int getOrderCount() {
        return orderCount;
    }
    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }
    public Map<Long, Integer> getTopProducts() {
        return topProducts;
    }


}
