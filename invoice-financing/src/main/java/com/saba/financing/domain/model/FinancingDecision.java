package com.saba.financing.domain.model;

import java.util.Currency;
import java.util.List;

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
        reasons = List.copyOf(reasons);
    }
}
