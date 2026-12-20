package com.zbank.creditscore.dto;

import java.math.BigDecimal;

public record ApplicationSubmittedEvent(
        Long eventId,
        Long applicationId,
        BigDecimal annualSalary,
        int existingCreditCards
) {

}
