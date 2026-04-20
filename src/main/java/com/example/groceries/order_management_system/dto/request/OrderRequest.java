package com.example.groceries.order_management_system.dto.request;

import java.util.List;

import com.example.groceries.order_management_system.model.enums.OrderStatus;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record OrderRequest(
        @NotNull(message = "User ID is required")
        Long userId,
        @NotNull(message = "Item IDs are required")
        @NotEmpty(message = "Order must contain at least one item")
        List<Long> itemIds,
        @NotNull(message = "Order status is required")
        OrderStatus status,
        String notes
        ) {

}
