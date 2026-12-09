package com.online.service.bus.dto.kafka;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record TicketBookedEvent(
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
) {
    public static TicketBookedEvent fromTicket(
            Long ticketId,
            Long userId,
            String busNumber,
            String source,
            String destination,
            String seatNumber,
            String status,
            LocalDateTime bookedAt) {
        return new TicketBookedEvent(
                UUID.randomUUID().toString(),
                "TICKET_BOOKED",
                ticketId,
                userId,
                busNumber,
                source,
                destination,
                seatNumber,
                status,
                bookedAt,
                Instant.now()
        );
    }
}