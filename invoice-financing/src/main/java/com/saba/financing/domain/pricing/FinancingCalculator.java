package com.saba.financing.domain.pricing;

import com.saba.financing.domain.model.FinancingTerms;
import com.saba.financing.domain.policy.FinancingPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class FinancingCalculator {

    private static final int MONEY_SCALE = 2;

    private static final RoundingMode ROUNDING_MODE =
            RoundingMode.HALF_UP;

    private static final BigDecimal DAYS_PER_PERIOD =
            BigDecimal.valueOf(30);

    public FinancingTerms calculate(
            BigDecimal invoiceAmount,
            long tenorDays,
            FinancingPolicy.RiskPricing pricing) {

        Objects.requireNonNull(invoiceAmount, "Invoice amount is required");
        Objects.requireNonNull(pricing, "Pricing is required");

        validateInputs(invoiceAmount, tenorDays, pricing);

        BigDecimal advanceRate = pricing.advanceRate();

        BigDecimal feeRate = pricing.feeRatePer30Days();

        BigDecimal advanceAmount = invoiceAmount
                .multiply(advanceRate)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        BigDecimal financingFee = invoiceAmount
                .multiply(feeRate)
                .multiply(BigDecimal.valueOf(tenorDays))
                .divide(
                        DAYS_PER_PERIOD,
                        MONEY_SCALE,
                        ROUNDING_MODE
                );

        BigDecimal reserveAmount = invoiceAmount
                .subtract(advanceAmount)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        BigDecimal remainingSettlement = reserveAmount
                .subtract(financingFee)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        BigDecimal totalSupplierProceeds = advanceAmount
                .add(remainingSettlement)
                .setScale(MONEY_SCALE, ROUNDING_MODE);

        return new FinancingTerms(
                advanceRate,
                advanceAmount,
                feeRate,
                financingFee,
                reserveAmount,
                remainingSettlement,
                totalSupplierProceeds
        );
    }

    private void validateInputs(
            BigDecimal invoiceAmount,
            long tenorDays,
            FinancingPolicy.RiskPricing pricing) {

        if (invoiceAmount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Invoice amount must be positive."
            );
        }

        if (invoiceAmount.stripTrailingZeros().scale() > MONEY_SCALE) {
            throw new IllegalArgumentException(
                    "Invoice amount cannot contain more than two decimal places."
            );
        }

        if (tenorDays <= 0) {
            throw new IllegalArgumentException(
                    "Tenor must be greater than zero."
            );
        }

        BigDecimal advanceRate = pricing.advanceRate();

        if (advanceRate.signum() <= 0
                || advanceRate.compareTo(BigDecimal.ONE) > 0) {

            throw new IllegalArgumentException(
                    "Advance rate must be greater than zero and at most one."
            );
        }

        if (pricing.feeRatePer30Days().signum() < 0) {

            throw new IllegalArgumentException(
                    "Fee rate cannot be negative."
            );
        }
    }
}