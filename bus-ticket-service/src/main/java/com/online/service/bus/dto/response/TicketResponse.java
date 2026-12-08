package com.online.service.bus.dto.response;

import java.time.LocalDateTime;

public record TicketResponse(
        Long ticketId,
        Long userId,
        String passengerName,
        String busNumber,
        String source,
        String destination,
        String seatNumber,
        String status,
        LocalDateTime bookedAt
) {}

