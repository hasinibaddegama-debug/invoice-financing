package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.math.BigDecimal;
import java.util.Optional;

public class InvoiceAmountRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        BigDecimal amount = context.invoice().amount();

        var eligibility = context.policy().eligibility();

        if (amount.compareTo(
                eligibility.minimumInvoiceAmount()) < 0) {

            return Optional.of(
                    new DecisionReason(
                            "INVOICE_AMOUNT_TOO_LOW",
                            "Invoice amount is below the minimum permitted amount.",
                            "ELG-004"
                    )
            );
        }

        if (amount.compareTo(
                eligibility.maximumInvoiceAmount()) > 0) {

            return Optional.of(
                    new DecisionReason(
                            "INVOICE_AMOUNT_TOO_HIGH",
                            "Invoice amount exceeds the maximum permitted amount.",
                            "ELG-004"
                    )
            );
        }

        return Optional.empty();
    }
}