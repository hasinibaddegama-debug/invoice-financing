package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.model.FinancingTerms;

import java.util.Optional;

public class FinancialTermsRule {

    public Optional<DecisionReason> evaluate(
            FinancingTerms terms) {

        if (terms.financingFee()
                .compareTo(terms.reserveAmount()) > 0) {

            return Optional.of(
                    new DecisionReason(
                            "FEE_EXCEEDS_RESERVE",
                            "The financing fee exceeds the available reserve.",
                            "FIN-001"
                    )
            );
        }

        return Optional.empty();
    }
}