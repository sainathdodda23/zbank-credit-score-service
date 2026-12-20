package com.zbank.creditscore.service;

import com.zbank.creditscore.dto.ApplicationSubmittedEvent;

import java.math.BigDecimal;

public interface CreditScoreService {
    Integer calculateCreditScore(
            BigDecimal annualSalary,
            int existingCreditCards
    );

    void processApplicationSubmittedEvent(
            ApplicationSubmittedEvent event
    );
}
