package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.Invoice;
import com.saba.financing.domain.model.DebtorProfile;
import com.saba.financing.domain.policy.FinancingPolicy;

import java.util.Optional;

public record EligibilityContext(

        Invoice invoice,
        Optional<DebtorProfile> debtor,
        FinancingPolicy policy,
        long tenorDays,
        boolean previouslyFinanced

) {
}