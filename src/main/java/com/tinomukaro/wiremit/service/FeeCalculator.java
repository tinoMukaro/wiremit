package com.tinomukaro.wiremit.service;
import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class FeeCalculator {
    private static final BigDecimal RATE = new BigDecimal("0.03");
    private static final BigDecimal MIN_FEE = new BigDecimal("2.00");
    private static final BigDecimal MIN_AMOUNT = new BigDecimal("10.00");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000.00");

    public BigDecimal calculateFee(BigDecimal amount) {
        if (amount == null
                || amount.compareTo(MIN_AMOUNT) < 0
                || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    "Amount must be between USD 10.00 and USD 1000.00");
        }

        return amount.multiply(RATE)
                .max(MIN_FEE)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
