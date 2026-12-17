package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.DecisionReason;

import java.util.List;
import java.util.Optional;

public class EligibilityRuleEngine {

    private final List<EligibilityRule> rules;

    public EligibilityRuleEngine(
            List<EligibilityRule> rules) {

        this.rules = List.copyOf(rules);
    }

    public List<DecisionReason> evaluate(
            EligibilityContext context) {

        return rules.stream()
                .map(rule -> rule.evaluate(context))
                .flatMap(Optional::stream)
                .toList();
    }
}