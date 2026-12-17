package com.saba.financing.domain.pricing;

import com.saba.financing.domain.model.FinancingTerms;
import com.saba.financing.domain.policy.FinancingPolicy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FinancingCalculatorTest {

    private final FinancingCalculator calculator =
            new FinancingCalculator();

    private final FinancingPolicy.RiskPricing lowRiskPricing =
            new FinancingPolicy.RiskPricing(
                    new BigDecimal("0.90"),
                    new BigDecimal("0.0075")
            );

    private final FinancingPolicy.RiskPricing mediumRiskPricing =
            new FinancingPolicy.RiskPricing(
                    new BigDecimal("0.80"),
                    new BigDecimal("0.0125")
            );

    @Test
    void shouldCalculateLowRiskFinancingTerms() {

        FinancingTerms terms = calculator.calculate(
                new BigDecimal("100000.00"),
                60,
                lowRiskPricing
        );

        assertEquals(
                new BigDecimal("90000.00"),
                terms.advanceAmount()
        );

        assertEquals(
                new BigDecimal("1500.00"),
                terms.financingFee()
        );

        assertEquals(
                new BigDecimal("10000.00"),
                terms.reserveAmount()
        );

        assertEquals(
                new BigDecimal("8500.00"),
                terms.remainingSettlement()
        );

        assertEquals(
                new BigDecimal("98500.00"),
                terms.totalSupplierProceeds()
        );
    }

    @Test
    void shouldCalculateMediumRiskFinancingTerms() {

        FinancingTerms terms = calculator.calculate(
                new BigDecimal("100000.00"),
                60,
                mediumRiskPricing
        );

        assertEquals(
                new BigDecimal("80000.00"),
                terms.advanceAmount()
        );

        assertEquals(
                new BigDecimal("2500.00"),
                terms.financingFee()
        );

        assertEquals(
                new BigDecimal("17500.00"),
                terms.remainingSettlement()
        );

        assertEquals(
                new BigDecimal("97500.00"),
                terms.totalSupplierProceeds()
        );
    }

    @Test
    void shouldProrateFeeFor45Days() {

        FinancingTerms terms = calculator.calculate(
                new BigDecimal("100000.00"),
                45,
                lowRiskPricing
        );

        assertEquals(
                new BigDecimal("1125.00"),
                terms.financingFee()
        );
    }

    @Test
    void shouldRoundMonetaryAmountsCorrectly() {

        FinancingTerms terms = calculator.calculate(
                new BigDecimal("1234.56"),
                31,
                lowRiskPricing
        );

        assertEquals(
                new BigDecimal("1111.10"),
                terms.advanceAmount()
        );

        assertEquals(
                new BigDecimal("9.57"),
                terms.financingFee()
        );

        assertEquals(
                new BigDecimal("113.89"),
                terms.remainingSettlement()
        );
    }

    @Test
    void shouldPreserveFinancialBalance() {

        BigDecimal invoiceAmount =
                new BigDecimal("100000.00");

        FinancingTerms terms = calculator.calculate(
                invoiceAmount,
                60,
                lowRiskPricing
        );

        BigDecimal total = terms.advanceAmount()
                .add(terms.remainingSettlement())
                .add(terms.financingFee());

        assertEquals(invoiceAmount, total);
    }

    @Test
    void shouldRejectNegativeInvoiceAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        new BigDecimal("-1000.00"),
                        60,
                        lowRiskPricing
                )
        );
    }

    @Test
    void shouldRejectZeroTenor() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        new BigDecimal("100000.00"),
                        0,
                        lowRiskPricing
                )
        );
    }

    @Test
    void shouldRejectAdvanceRateAbove100Percent() {

        var invalidPricing = new FinancingPolicy.RiskPricing(
                new BigDecimal("1.10"),
                new BigDecimal("0.0075")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        new BigDecimal("100000.00"),
                        60,
                        invalidPricing
                )
        );
    }

    @Test
    void shouldRejectNegativeFeeRate() {

        var invalidPricing = new FinancingPolicy.RiskPricing(
                new BigDecimal("0.90"),
                new BigDecimal("-0.01")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        new BigDecimal("100000.00"),
                        60,
                        invalidPricing
                )
        );
    }

    @Test
    void shouldRejectExcessiveMonetaryPrecision() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        new BigDecimal("1000.123"),
                        60,
                        lowRiskPricing
                )
        );
    }
}