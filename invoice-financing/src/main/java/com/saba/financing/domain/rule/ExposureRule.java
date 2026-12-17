package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.DebtorProfile;
import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.model.FinancingTerms;
import com.saba.financing.domain.policy.FinancingPolicy;

import java.math.BigDecimal;
import java.util.Optional;

public class ExposureRule {

    public Optional<DecisionReason> evaluate(
            DebtorProfile debtor,
            FinancingTerms terms,
            FinancingPolicy policy) {

        BigDecimal projectedExposure = debtor
                .existingExposure()
                .add(terms.advanceAmount());

        BigDecimal maximumExposure = policy
                .exposure()
                .maximumDebtorExposure();

        if (projectedExposure.compareTo(maximumExposure) > 0) {

            return Optional.of(
                    new DecisionReason(
                            "DEBTOR_EXPOSURE_LIMIT_EXCEEDED",
                            "Projected debtor exposure of "
                                    + projectedExposure.toPlainString()
                                    + " EUR exceeds the permitted limit of "
                                    + maximumExposure.toPlainString()
                                    + " EUR.",
                            "EXP-001"
                    )
            );
        }

        return Optional.empty();
    }
}