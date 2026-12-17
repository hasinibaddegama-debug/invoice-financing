package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.DecisionReason;

import java.util.Optional;

public interface EligibilityRule {

    Optional<DecisionReason> evaluate(
            EligibilityContext context
    );
}