package com.zbank.creditscore.consumer;

import com.zbank.creditscore.dto.ApplicationSubmittedEvent;
import com.zbank.creditscore.service.CreditScoreService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationSubmittedConsumer {
    private final CreditScoreService creditScoreService;

    public ApplicationSubmittedConsumer(CreditScoreService creditScoreService) {
        this.creditScoreService = creditScoreService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.application-submitted}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ApplicationSubmittedEvent event)
    {
        System.out.println("Received Application Submitted Event");
        System.out.println("Event ID: " + event.eventId());
        System.out.println("Application ID: " + event.applicationId());

        creditScoreService.processApplicationSubmittedEvent(event);

    }

}
