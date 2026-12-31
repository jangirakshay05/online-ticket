package com.online.service.bus.component;


import com.online.service.bus.dto.kafka.TicketBookedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class BusTicketEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BusTicketEventProducer.class);
    public static final String TOPIC = "bus-ticket-events";

    private final KafkaTemplate<String, TicketBookedEvent> kafkaTemplate;

    public BusTicketEventProducer(KafkaTemplate<String, TicketBookedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishAfterCommit(TicketBookedEvent event) {
        Runnable sendAction = () -> {
            String key = String.valueOf(event.ticketId());
            kafkaTemplate.send(TOPIC, key, event).whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish eventId={} ticketId={}", event.eventId(), event.ticketId(), ex);
                } else {
                    log.info("Published eventId={} to topic={} partition={} offset={}",
                            event.eventId(),
                            TOPIC,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendAction.run();
                }
            });
        } else {
            sendAction.run();
        }
    }
}