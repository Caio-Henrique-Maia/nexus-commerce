package com.nexus.commerce.orders.dto;


import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Please inform a name")
        @Size(min = 5, max = 150, message = "The name must be between 5 and 150 characters")
        String name,
        @PositiveOrZero(message = "The price must be a positive value")
        BigDecimal price,
        @Nullable // Nullabe pq a entidade já persiste o default 0
        Integer stockQuantity
) {
}
