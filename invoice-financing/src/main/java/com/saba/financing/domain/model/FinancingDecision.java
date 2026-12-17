package com.saba.financing.domain.model;

import java.util.Currency;
import java.util.List;
import java.util.Objects;

public record FinancingDecision(

        String invoiceId,
        DecisionStatus decision,
        Currency currency,
        long tenorDays,
        String policyVersion,
        FinancingTerms terms,
        List<DecisionReason> reasons

) {

    public FinancingDecision {

        Objects.requireNonNull(decision);
        reasons = List.copyOf(reasons);

        if (decision == DecisionStatus.FINANCE) {

            if (terms == null || !reasons.isEmpty()) {

                throw new IllegalArgumentException(
                        "Approved decisions require terms and no decline reasons."
                );
            }
        }

        if (decision == DecisionStatus.DECLINE) {

            if (terms != null || reasons.isEmpty()) {

                throw new IllegalArgumentException(
                        "Declined decisions require reasons and no financing terms."
                );
            }
        }
    }

    public static FinancingDecision finance(
            Invoice invoice,
            long tenorDays,
            String policyVersion,
            FinancingTerms terms) {

        return new FinancingDecision(
                invoice.invoiceId(),
                DecisionStatus.FINANCE,
                invoice.currency(),
                tenorDays,
                policyVersion,
                terms,
                List.of()
        );
    }

    public static FinancingDecision decline(
            Invoice invoice,
            long tenorDays,
            String policyVersion,
            List<DecisionReason> reasons) {

        return new FinancingDecision(
                invoice.invoiceId(),
                DecisionStatus.DECLINE,
                invoice.currency(),
                tenorDays,
                policyVersion,
                null,
                reasons
        );
    }
}