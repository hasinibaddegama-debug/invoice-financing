package com.saba.financing.domain.model;

import java.math.BigDecimal;

public record DebtorProfile(

        String debtorId,
        RiskLevel riskLevel,
        BigDecimal existingExposure

) {
}
