package com.saba.financing.domain.repository;

import com.saba.financing.domain.model.DebtorProfile;

import java.util.Optional;

public interface DebtorRepository {

    Optional<DebtorProfile> findById(String debtorId);
}