package com.tinomukaro.wiremit.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTransferRequest(

        @NotNull(message = "customerId is required")
        @Positive(message = "customerId must be positive")
        Long customerId,

        @NotNull(message = "recipientId is required")
        @Positive(message = "recipientId must be positive")
        Long recipientId,

        @NotNull(message = "amount is required")
        @DecimalMin(
                value = "10.00",
                message = "Amount must be at least USD 10.00")
        @DecimalMax(
                value = "1000.00",
                message = "Amount must not exceed USD 1000.00")
        @Digits(
                integer = 4,
                fraction = 2,
                message = "Amount must have at most 4 integer digits and 2 decimal places")
        BigDecimal amount
) {
}
