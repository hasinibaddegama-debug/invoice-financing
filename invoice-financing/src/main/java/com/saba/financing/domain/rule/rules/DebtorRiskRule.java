package com.saba.financing.domain.rule.rules;

import com.saba.financing.domain.model.DecisionReason;
import com.saba.financing.domain.model.RiskLevel;
import com.saba.financing.domain.rule.EligibilityContext;
import com.saba.financing.domain.rule.EligibilityRule;

import java.util.Optional;

public class DebtorRiskRule implements EligibilityRule {

    @Override
    public Optional<DecisionReason> evaluate(
            EligibilityContext context) {

        return context.debtor()
                .filter(debtor ->
                        debtor.riskLevel() == RiskLevel.HIGH)
                .map(debtor ->
                        new DecisionReason(
                                "HIGH_RISK_DEBTOR",
                                "High-risk debtors are not eligible for financing.",
                                "RSK-002"
                        )
                );
    }
}