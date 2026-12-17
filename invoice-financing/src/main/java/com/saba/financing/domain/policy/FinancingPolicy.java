package com.saba.financing.domain.policy;

import java.math.BigDecimal;
import java.util.Currency;

public record FinancingPolicy(

        String policyVersion,
        Eligibility eligibility,
        Exposure exposure,
        Pricing pricing

) {

    public record Eligibility(
            Currency supportedCurrency,
            BigDecimal minimumInvoiceAmount,
            BigDecimal maximumInvoiceAmount,
            int maximumTenorDays
    ) {
    }

    public record Exposure(
            BigDecimal maximumDebtorExposure
    ) {
    }

    public record Pricing(
            RiskPricing lowRisk,
            RiskPricing mediumRisk
    ) {
    }

    public record RiskPricing(
            BigDecimal advanceRate,
            BigDecimal feeRatePer30Days
    ) {
    }
}