package com.laundry.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "laundry_orders")
public class LaundryOrder extends PanacheEntity {

    @Column(name = "order_code", nullable = false, unique = true, length = 40)
    public String orderCode;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    public Customer customer;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    public LaundryService service;

    @Column(name = "weight_kg", nullable = false)
    public BigDecimal weightKg;

    @Column(name = "total_price", nullable = false)
    public BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public OrderStatus status = OrderStatus.DITERIMA;

    @Column(name = "order_date", nullable = false)
    public LocalDateTime orderDate;

    @Column(name = "estimated_date")
    public LocalDate estimatedDate;

    @Column(length = 255)
    public String notes;

    @Column(nullable = false)
    public boolean paid = false;

    public LaundryOrder() {
        this.orderDate = LocalDateTime.now();
    }

    public static List<LaundryOrder> findByStatus(OrderStatus status) {
        return list("status", status);
    }

    public static LaundryOrder findByCode(String code) {
        return find("orderCode", code).firstResult();
    }

    public static List<LaundryOrder> orderedByDateDesc() {
        return listAll(io.quarkus.panache.common.Sort.by("orderDate").descending());
    }
}
