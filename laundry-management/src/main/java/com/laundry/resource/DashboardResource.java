package com.laundry.resource;

import com.laundry.dto.DashboardSummary;
import com.laundry.model.Customer;
import com.laundry.model.LaundryOrder;
import com.laundry.model.OrderStatus;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.util.List;

@Path("/api/dashboard")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {

    @GET
    @Path("/summary")
    public DashboardSummary summary() {
        long totalCustomers = Customer.count();
        long totalOrders = LaundryOrder.count();
        long ordersInProgress = LaundryOrder.count("status in ?1",
                List.of(OrderStatus.DITERIMA, OrderStatus.DICUCI, OrderStatus.DIKERINGKAN, OrderStatus.DISETRIKA));
        long ordersReady = LaundryOrder.count("status", OrderStatus.SIAP_DIAMBIL);

        List<LaundryOrder> allOrders = LaundryOrder.listAll();
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> o.paid)
                .map(o -> o.totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSummary(totalCustomers, totalOrders, ordersInProgress, ordersReady, totalRevenue);
    }
}
