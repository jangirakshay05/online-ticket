package com.online.service.user.component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class TicketEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TicketEventConsumer.class);

    // Demo/learning ke liye in-memory; production mein DB/Redis mein store karein
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 1000, multiplier = 2.0),
            dltTopicSuffix = ".DLT"
    )
    @KafkaListener(
            topics = "bus-ticket-events",
            groupId = "${KAFKA_CONSUMER_GROUP:user-service-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeTicketEvent(TicketEventMessage event) {
        if (event == null || event.eventId() == null) {
            log.warn("Received null or invalid event payload");
            return;
        }

        if (!processedEventIds.add(event.eventId())) {
            log.info("Duplicate event skipped: eventId={} ticketId={}", event.eventId(), event.ticketId());
            return;
        }

        log.info(
                "Processed Kafka eventId={} type={} ticketId={} userId={} busNumber={} seatNumber={} status={}",
                event.eventId(),
                event.eventType(),
                event.ticketId(),
                event.userId(),
                event.busNumber(),
                event.seatNumber(),
                event.status()
        );

        // Yahan aap user-service ka downstream kaam add kar sakte hain (jaise audit/notification log)
    }

    @DltHandler
    public void handleDlt(
            TicketEventMessage event,
            @Header(name = KafkaHeaders.EXCEPTION_MESSAGE, required = false) String errorMessage
    ) {
        log.error(
                "Event sent to DLT after retries: eventId={} ticketId={} userId={} reason={}",
                event != null ? event.eventId() : null,
                event != null ? event.ticketId() : null,
                event != null ? event.userId() : null,
                errorMessage
        );
    }

    public record TicketEventMessage(
            String eventId,
            String eventType,
            Long ticketId,
            Long userId,
            String busNumber,
            String source,
            String destination,
            String seatNumber,
            String status,
            LocalDateTime bookedAt,
            Instant occurredAt
    ) {}
}