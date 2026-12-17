package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.DebtorProfile;
import com.saba.financing.domain.model.FinancingTerms;
import com.saba.financing.domain.model.RiskLevel;
import com.saba.financing.domain.policy.FinancingPolicy;
import com.saba.financing.domain.pricing.FinancingCalculator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class ExposureRuleTest {

    private final ExposureRule exposureRule =
            new ExposureRule();

    private final FinancingCalculator calculator =
            new FinancingCalculator();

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

    private FinancingTerms createTerms() {

        return calculator.calculate(
                new BigDecimal("100000.00"),
                60,
                policy.pricing().lowRisk()
        );
    }

    private DebtorProfile createDebtor(String exposure) {

        return new DebtorProfile(
                "DEB-001",
                RiskLevel.LOW,
                new BigDecimal(exposure)
        );
    }

    @Test
    void shouldAcceptExposureWithinLimit() {

        var result = exposureRule.evaluate(
                createDebtor("50000.00"),
                createTerms(),
                policy
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeclineExposureAboveLimit() {

        var result = exposureRule.evaluate(
                createDebtor("200000.00"),
                createTerms(),
                policy
        );

        assertTrue(result.isPresent());

        assertEquals(
                "DEBTOR_EXPOSURE_LIMIT_EXCEEDED",
                result.orElseThrow().code()
        );
    }

    @Test
    void shouldAcceptExposureExactlyAtLimit() {

        var result = exposureRule.evaluate(
                createDebtor("160000.00"),
                createTerms(),
                policy
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeclineExposureOneCentAboveLimit() {

        var result = exposureRule.evaluate(
                createDebtor("160000.01"),
                createTerms(),
                policy
        );

        assertTrue(result.isPresent());
    }

    @Test
    void shouldDeclineDebtorAlreadyAtExposureLimit() {

        var result = exposureRule.evaluate(
                createDebtor("250000.00"),
                createTerms(),
                policy
        );

        assertTrue(result.isPresent());
    }
}