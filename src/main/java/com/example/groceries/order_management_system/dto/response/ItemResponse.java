package com.example.groceries.order_management_system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ItemResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String category,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
        ) {

}
