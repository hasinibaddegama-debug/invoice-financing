package com.saba.financing.domain.pricing;

import com.saba.financing.domain.model.RiskLevel;
import com.saba.financing.domain.policy.FinancingPolicy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class RiskBasedPricingStrategyTest {

    private final RiskBasedPricingStrategy strategy =
            new RiskBasedPricingStrategy();

    private final FinancingPolicy policy =
            new FinancingPolicy(
                    "1.0",
                    new FinancingPolicy.Eligibility(
                            Currency.getInstance("EUR"),
                            new BigDecimal("1000.00"),
                            new BigDecimal("500000.00"),
                            120
                    ),
                    new FinancingPolicy.Exposure(
                            new BigDecimal("250000.00")
                    ),
                    new FinancingPolicy.Pricing(
                            new FinancingPolicy.RiskPricing(
                                    new BigDecimal("0.90"),
                                    new BigDecimal("0.0075")
                            ),
                            new FinancingPolicy.RiskPricing(
                                    new BigDecimal("0.80"),
                                    new BigDecimal("0.0125")
                            )
                    )
            );

    @Test
    void shouldReturnLowRiskPricing() {

        var pricing = strategy.determinePricing(
                RiskLevel.LOW,
                policy
        );

        assertEquals(
                new BigDecimal("0.90"),
                pricing.advanceRate()
        );

        assertEquals(
                new BigDecimal("0.0075"),
                pricing.feeRatePer30Days()
        );
    }

    @Test
    void shouldReturnMediumRiskPricing() {

        var pricing = strategy.determinePricing(
                RiskLevel.MEDIUM,
                policy
        );

        assertEquals(
                new BigDecimal("0.80"),
                pricing.advanceRate()
        );

        assertEquals(
                new BigDecimal("0.0125"),
                pricing.feeRatePer30Days()
        );
    }

    @Test
    void shouldRejectHighRiskPricing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> strategy.determinePricing(
                        RiskLevel.HIGH,
                        policy
                )
        );
    }
}