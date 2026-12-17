package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class KnownDebtorRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        if (context.debtor().isEmpty()) {

            return Optional.of(
                    new DecisionReason(
                            "UNKNOWN_DEBTOR",
                            "Debtor credit information is unavailable.",
                            "RSK-001"
                    )
            );
        }

        return Optional.empty();
    }
}