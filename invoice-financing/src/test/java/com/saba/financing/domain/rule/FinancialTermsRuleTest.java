package com.saba.financing.domain.rule;

import com.saba.financing.domain.policy.FinancingPolicy;
import com.saba.financing.domain.pricing.FinancingCalculator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FinancialTermsRuleTest {

    private final FinancialTermsRule rule =
            new FinancialTermsRule();

    private final FinancingCalculator calculator =
            new FinancingCalculator();

    @Test
    void shouldAcceptFeeBelowReserve() {

        var pricing = new FinancingPolicy.RiskPricing(
                new BigDecimal("0.90"),
                new BigDecimal("0.0075")
        );

        var terms = calculator.calculate(
                new BigDecimal("100000.00"),
                60,
                pricing
        );

        assertTrue(rule.evaluate(terms).isEmpty());
    }

    @Test
    void shouldDeclineFeeAboveReserve() {

        var pricing = new FinancingPolicy.RiskPricing(
                new BigDecimal("0.98"),
                new BigDecimal("0.015")
        );

        var terms = calculator.calculate(
                new BigDecimal("100000.00"),
                60,
                pricing
        );

        var result = rule.evaluate(terms);

        assertTrue(result.isPresent());

        assertEquals(
                "FEE_EXCEEDS_RESERVE",
                result.orElseThrow().code()
        );
    }

    @Test
    void shouldAcceptFeeExactlyEqualToReserve() {

        var pricing = new FinancingPolicy.RiskPricing(
                new BigDecimal("0.98"),
                new BigDecimal("0.01")
        );

        var terms = calculator.calculate(
                new BigDecimal("100000.00"),
                60,
                pricing
        );

        assertEquals(
                new BigDecimal("0.00"),
                terms.remainingSettlement()
        );

        assertTrue(rule.evaluate(terms).isEmpty());
    }
}