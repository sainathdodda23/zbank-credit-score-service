
package com.zbank.creditscore.dto;

public record CreditScoreCalculatedEvent(
        Long eventId,
        Long applicationId,
        Integer creditScore,
        String status
) {
}
