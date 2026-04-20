package com.example.groceries.order_management_system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.groceries.order_management_system.model.enums.OrderStatus;

public record OrderResponse(
        Long id,
        Long userId,
        String userName,
        List<ItemResponse> items,
        OrderStatus status,
        BigDecimal totalAmount,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
        ) {

}
