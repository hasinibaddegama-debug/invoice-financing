package com.saba.financing.infrastructure.web.controller;

import com.saba.financing.application.service.FinancingDecisionService;
import com.saba.financing.domain.model.FinancingDecision;
import com.saba.financing.infrastructure.web.dto.InvoiceRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/financing")
public class FinancingController {

    private final FinancingDecisionService decisionService;

    public FinancingController(
            FinancingDecisionService decisionService) {

        this.decisionService = decisionService;
    }

    @PostMapping("/decisions")
    public ResponseEntity<FinancingDecision> evaluate(
            @Valid @RequestBody InvoiceRequest request) {

        FinancingDecision decision =
                decisionService.evaluate(request.toDomain());

        return ResponseEntity.ok(decision);
    }
}