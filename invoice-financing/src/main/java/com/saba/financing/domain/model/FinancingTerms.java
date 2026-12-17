package com.saba.financing.domain.model;

import java.math.BigDecimal;

public record FinancingTerms(

        BigDecimal advanceRate,
        BigDecimal advanceAmount,
        BigDecimal feeRatePer30Days,
        BigDecimal financingFee,
        BigDecimal reserveAmount,
        BigDecimal remainingSettlement,
        BigDecimal totalSupplierProceeds

) {
}
