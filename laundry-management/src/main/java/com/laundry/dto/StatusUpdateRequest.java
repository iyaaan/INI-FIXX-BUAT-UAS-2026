package com.laundry.dto;

import com.laundry.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequest {

    @NotNull(message = "status wajib diisi")
    public OrderStatus status;
}
