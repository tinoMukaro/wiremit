package com.tinomukaro.wiremit.service;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
public class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    @ParameterizedTest
    @CsvSource({
            "10.00, 2.00",
            "50.00, 2.00",
            "66.67, 2.00",
            "100.00, 3.00",
            "1000.00, 30.00",
            "66.83, 2.00",
            "66.84, 2.01",
            "67.50, 2.03"
    })
    void calculatesExpectedFee(String amount, String expectedFee) {
        BigDecimal actual = calculator.calculateFee(
                new BigDecimal(amount));

        assertEquals(new BigDecimal(expectedFee), actual);
    }

    @ParameterizedTest
    @ValueSource(strings = {"9.99", "1000.01"})
    void rejectsAmountsOutsideAllowedRange(String amount) {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateFee(new BigDecimal(amount)));
    }

    @Test
    void rejectsMissingAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateFee(null));
    }
}
