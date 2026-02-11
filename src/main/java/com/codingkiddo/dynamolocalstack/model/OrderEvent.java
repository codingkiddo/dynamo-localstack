package com.codingkiddo.dynamolocalstack.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderEvent(@NotBlank String orderId, @NotBlank String userId, @NotNull BigDecimal amount) {
}
