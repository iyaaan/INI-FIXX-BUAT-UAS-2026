package com.laundry.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class OrderRequest {

    @NotNull(message = "customerId wajib diisi")
    public Long customerId;

    @NotNull(message = "serviceId wajib diisi")
    public Long serviceId;

    @NotNull(message = "Berat (kg) wajib diisi")
    @Positive(message = "Berat harus lebih dari 0")
    public BigDecimal weightKg;

    public String notes;
}
