package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class DuplicateInvoiceRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        if (context.previouslyFinanced()) {

            return Optional.of(
                    new DecisionReason(
                            "INVOICE_ALREADY_FINANCED",
                            "This invoice has already been financed.",
                            "ELG-006"
                    )
            );
        }

        return Optional.empty();
    }
}