package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class TenorRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        long tenorDays = context.tenorDays();

        int maximumTenor =
                context.policy()
                        .eligibility()
                        .maximumTenorDays();

        if (tenorDays <= 0) {

            return Optional.of(
                    new DecisionReason(
                            "INVOICE_DUE_OR_OVERDUE",
                            "Invoice is already due or overdue.",
                            "ELG-005"
                    )
            );
        }

        if (tenorDays > maximumTenor) {

            return Optional.of(
                    new DecisionReason(
                            "TENOR_LIMIT_EXCEEDED",
                            "Remaining tenor exceeds the maximum of "
                                    + maximumTenor + " days.",
                            "ELG-005"
                    )
            );
        }

        return Optional.empty();
    }
}