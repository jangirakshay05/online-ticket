package com.online.service.bus.controller;

import com.online.service.bus.dto.request.TicketRequest;
import com.online.service.bus.dto.response.TicketResponse;
import com.online.service.bus.service.BusTicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bus-tickets")
public class BusTicketController {

    private final BusTicketService ticketService;

    public BusTicketController(BusTicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> bookTicket(@Valid @RequestBody TicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.bookTicket(request));
    }
}

