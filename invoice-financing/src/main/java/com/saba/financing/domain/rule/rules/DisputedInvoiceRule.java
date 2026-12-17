package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class DisputedInvoiceRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        if (context.invoice().disputed()) {

            return Optional.of(
                    new DecisionReason(
                            "INVOICE_DISPUTED",
                            "Disputed invoices are not eligible for financing.",
                            "ELG-001"
                    )
            );
        }

        return Optional.empty();
    }
}