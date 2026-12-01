package com.nexus.commerce.payments.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(

        @NotNull(message = "Product ID is required")
        @Positive(message = "Product ID must be a positive value")
        Long productId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be a positive value")
        Integer quantity
//TODO: JOGAR NO GENERAL EXCEPTION HANDLER O .MethodArgumentNotValidException
) {
}
