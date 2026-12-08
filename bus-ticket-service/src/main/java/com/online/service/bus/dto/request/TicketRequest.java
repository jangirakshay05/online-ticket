package com.online.service.bus.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TicketRequest(
        @NotNull(message = "User ID is required") Long userId,
        @NotBlank(message = "Bus number is required") String busNumber,
        @NotBlank(message = "Source is required") String source,
        @NotBlank(message = "Destination is required") String destination,
        @NotBlank(message = "Seat number is required") String seatNumber
) {}

