package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class CurrencyRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        var supportedCurrency =
                context.policy()
                        .eligibility()
                        .supportedCurrency();

        if (!supportedCurrency.equals(
                context.invoice().currency())) {

            return Optional.of(
                    new DecisionReason(
                            "UNSUPPORTED_CURRENCY",
                            "Only " + supportedCurrency
                                    + " invoices are supported.",
                            "ELG-003"
                    )
            );
        }

        return Optional.empty();
    }
}