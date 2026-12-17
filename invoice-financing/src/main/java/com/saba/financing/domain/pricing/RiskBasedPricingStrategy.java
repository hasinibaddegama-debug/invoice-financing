package com.saba.financing.domain.pricing;

import com.saba.financing.domain.model.RiskLevel;
import com.saba.financing.domain.policy.FinancingPolicy;

import java.util.Objects;

public class RiskBasedPricingStrategy {

    public FinancingPolicy.RiskPricing determinePricing(
            RiskLevel riskLevel,
            FinancingPolicy policy) {

        Objects.requireNonNull(riskLevel, "Risk level is required");
        Objects.requireNonNull(policy, "Financing policy is required");

        return switch (riskLevel) {

            case LOW -> policy.pricing().lowRisk();

            case MEDIUM -> policy.pricing().mediumRisk();

            case HIGH -> throw new IllegalArgumentException(
                    "High-risk debtors are not eligible for financing."
            );
        };
    }
}