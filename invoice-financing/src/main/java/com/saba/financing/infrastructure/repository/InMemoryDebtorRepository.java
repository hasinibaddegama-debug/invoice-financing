package com.saba.financing.infrastructure.repository;

import com.saba.financing.domain.model.DebtorProfile;
import com.saba.financing.domain.model.RiskLevel;
import com.saba.financing.domain.repository.DebtorRepository;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryDebtorRepository
        implements DebtorRepository {

    private final Map<String, DebtorProfile> debtors = Map.of(

            "DEB-001", new DebtorProfile(
                    "DEB-001",
                    RiskLevel.LOW,
                    new BigDecimal("50000.00")
            ),

            "DEB-002", new DebtorProfile(
                    "DEB-002",
                    RiskLevel.MEDIUM,
                    new BigDecimal("30000.00")
            ),

            "DEB-003", new DebtorProfile(
                    "DEB-003",
                    RiskLevel.HIGH,
                    new BigDecimal("10000.00")
            ),

            "DEB-004", new DebtorProfile(
                    "DEB-004",
                    RiskLevel.LOW,
                    new BigDecimal("200000.00")
            ),

            "DEB-005", new DebtorProfile(
                    "DEB-005",
                    RiskLevel.LOW,
                    new BigDecimal("250000.00")
            )
    );

    @Override
    public Optional<DebtorProfile> findById(
            String debtorId) {

        return Optional.ofNullable(
                debtors.get(debtorId)
        );
    }
}