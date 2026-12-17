package com.saba.financing.domain.model;

public record DecisionReason(

        String code,
        String message,
        String policyReference

) {
}
