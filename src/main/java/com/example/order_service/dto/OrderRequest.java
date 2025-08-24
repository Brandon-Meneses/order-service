package com.example.order_service.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderRequest(
        String idempotencyKey,
        String userId,
        @NotEmpty List<OrderItem> items,
        String paymentToken,
        String currency
) {}