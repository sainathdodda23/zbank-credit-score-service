package com.zbank.creditscore.producer;

import com.zbank.creditscore.dto.CreditScoreCalculatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CreditScoreEventProducer {

    private final KafkaTemplate<String, CreditScoreCalculatedEvent> kafkaTemplate;

    public CreditScoreEventProducer(
            KafkaTemplate<String, CreditScoreCalculatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCreditScoreCalculated(CreditScoreCalculatedEvent event) {
        kafkaTemplate.send(
                "credit-score-calculated",
                event.applicationId().toString(),
                event
        );
    }
}
