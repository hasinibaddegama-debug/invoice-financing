package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class InvoiceVerificationRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        if (!context.invoice().verified()) {

            return Optional.of(
                    new DecisionReason(
                            "INVOICE_NOT_VERIFIED",
                            "Invoice must be verified before financing.",
                            "ELG-002"
                    )
            );
        }

        return Optional.empty();
    }
}