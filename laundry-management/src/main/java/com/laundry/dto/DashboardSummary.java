package com.laundry.dto;

import java.math.BigDecimal;

public class DashboardSummary {
    public long totalCustomers;
    public long totalOrders;
    public long ordersInProgress;
    public long ordersReady;
    public BigDecimal totalRevenue;

    public DashboardSummary(long totalCustomers, long totalOrders, long ordersInProgress,
                             long ordersReady, BigDecimal totalRevenue) {
        this.totalCustomers = totalCustomers;
        this.totalOrders = totalOrders;
        this.ordersInProgress = ordersInProgress;
        this.ordersReady = ordersReady;
        this.totalRevenue = totalRevenue;
    }
}
