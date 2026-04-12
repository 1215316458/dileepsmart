package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import com.ecommerce.dileepsmart.models.Order;

public class SalesReportAccumulator {
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private int orderCount = 0;
    private BigDecimal averageOrderValue = BigDecimal.ZERO;
    private Map<Long, Integer> topProducts = new HashMap<>();

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    public int getOrderCount() {
        return orderCount;
    }
    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }
    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }
    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
    public Map<Long, Integer> getTopProducts() {
        return topProducts;
    }
    public void setTopProducts(Map<Long, Integer> topProducts) {
        this.topProducts = topProducts;
    }

    public void accumulate(Order order) {
        this.totalRevenue = this.totalRevenue.add(order.getTotalAmount());
        this.orderCount++;
        // Logic to update top products can be added here
        order.getItems().forEach(item -> 
            topProducts.merge(item.getProduct().getId(), item.getQuantity(), Integer::sum));
    }

    public void combine(SalesReportAccumulator other) {
        this.totalRevenue = this.totalRevenue.add(other.totalRevenue);
        this.orderCount += other.orderCount;
        other.topProducts.forEach((productId, quantity) ->
            this.topProducts.merge(productId, quantity, Integer::sum));
    }

    public SalesReport toReport() {
this.averageOrderValue = orderCount > 0 
    ? this.totalRevenue.divide(BigDecimal.valueOf(this.orderCount), 2, java.math.RoundingMode.HALF_UP) 
    : BigDecimal.ZERO;        return new SalesReport(this.totalRevenue, this.orderCount, this.averageOrderValue, this.topProducts);
    }


}
