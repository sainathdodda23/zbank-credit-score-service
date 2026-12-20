
package com.zbank.creditscore.service;

import com.zbank.creditscore.dto.ApplicationSubmittedEvent;
import com.zbank.creditscore.dto.CreditScoreCalculatedEvent;
import com.zbank.creditscore.entity.CreditScore;
import com.zbank.creditscore.entity.ProcessedEvent;
import com.zbank.creditscore.producer.CreditScoreEventProducer;
import com.zbank.creditscore.repository.CreditScoreRepository;
import com.zbank.creditscore.repository.ProcessedEventRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CreditScoreServiceImpl implements CreditScoreService {

    private final CreditScoreRepository creditScoreRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final CreditScoreEventProducer creditScoreEventProducer;

    @Override
    public Integer calculateCreditScore(
            BigDecimal annualSalary,
            int existingCreditCards) {

        if (annualSalary == null ||
                annualSalary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Annual salary must be greater than zero");
        }

        if (existingCreditCards < 0) {
            throw new IllegalArgumentException(
                    "Existing credit cards cannot be negative");
        }

        if (existingCreditCards >= 2) {
            return 300;
        }

        if (annualSalary.compareTo(new BigDecimal("200000")) > 0) {
            return 500;
        }

        if (annualSalary.compareTo(new BigDecimal("50000")) > 0 &&
                annualSalary.compareTo(new BigDecimal("200000")) < 0) {
            return 150;
        }

        if (annualSalary.compareTo(new BigDecimal("50000")) < 0) {
            return 50;
        }

        throw new IllegalArgumentException(
                "Credit score cannot be calculated for salary exactly at boundary");
    }

    @Override
    @Transactional
    public void processApplicationSubmittedEvent(
            ApplicationSubmittedEvent event) {

        // 1. Validate incoming event
        if (event == null ||
                event.eventId() == null ||
                event.applicationId() == null) {
            throw new IllegalArgumentException(
                    "Event ID and Application ID are required");
        }

        // 2. Check duplicate event
        if (processedEventRepository.existsByEventId(event.eventId())) {
            System.out.println(
                    "Duplicate event ignored: " + event.eventId());
            return;
        }

        // 3. Calculate credit score
        Integer score = calculateCreditScore(
                event.annualSalary(),
                event.existingCreditCards());

        // 4. Create and save credit score
        CreditScore creditScore = new CreditScore();

        creditScore.setApplicationId(event.applicationId());
        creditScore.setScore(score);

        if (score == 50) {
            creditScore.setStatus("ADDITIONAL_DOCUMENTS_REQUIRED");
        } else {
            creditScore.setStatus("CALCULATED");
        }

        creditScoreRepository.save(creditScore);

        // 5. Create and save incoming event history
        ProcessedEvent processedEvent = new ProcessedEvent();

        processedEvent.setEventId(event.eventId());
        processedEvent.setEventType("APPLICATION_SUBMITTED");

        processedEventRepository.save(processedEvent);

        // 6. Prepare outgoing event
        CreditScoreCalculatedEvent calculatedEvent =
                new CreditScoreCalculatedEvent(
                        event.eventId(),
                        event.applicationId(),
                        score,
                        creditScore.getStatus()
                );

        // 7. Publish only after database transaction commits
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        creditScoreEventProducer
                                .publishCreditScoreCalculated(calculatedEvent);
                    }
                }
        );

        System.out.println(
                "Credit score calculated successfully. Application ID: "
                        + event.applicationId()
                        + ", Score: " + score
                        + ", Status: " + creditScore.getStatus());
    }
}
