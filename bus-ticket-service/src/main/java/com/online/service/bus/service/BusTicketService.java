package com.online.service.bus.service;

import com.online.service.bus.component.BusTicketEventProducer;
import com.online.service.bus.dto.kafka.TicketBookedEvent;
import com.online.service.bus.dto.request.TicketRequest;
import com.online.service.bus.dto.response.TicketResponse;
import com.online.service.bus.dto.response.UserResponse;
import com.online.service.bus.entity.BusTicket;
import com.online.service.bus.repo.BusTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class BusTicketService {

    private final BusTicketRepository ticketRepository;
    private final RestClient userRestClient;
    private final BusTicketEventProducer eventProducer;

    public BusTicketService(
            BusTicketRepository ticketRepository,
            RestClient userRestClient,
            BusTicketEventProducer eventProducer) {
        this.ticketRepository = ticketRepository;
        this.userRestClient = userRestClient;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public TicketResponse bookTicket(TicketRequest request) {
        // 1. Inter-service REST call to user-service
        UserResponse user = userRestClient.get()
                .uri("/api/users/{id}", request.userId())
                .retrieve()
                .body(UserResponse.class);

        if (user == null) {
            throw new IllegalArgumentException("Invalid User ID: " + request.userId());
        }

        // 2. Save ticket in busticket schema
        BusTicket ticket = new BusTicket();
        ticket.setUserId(request.userId());
        ticket.setBusNumber(request.busNumber());
        ticket.setSource(request.source());
        ticket.setDestination(request.destination());
        ticket.setSeatNumber(request.seatNumber());

        BusTicket saved = ticketRepository.save(ticket);

        // 3. Publish event after DB transaction commits
        TicketBookedEvent event = TicketBookedEvent.fromTicket(
                saved.getId(),
                saved.getUserId(),
                saved.getBusNumber(),
                saved.getSource(),
                saved.getDestination(),
                saved.getSeatNumber(),
                saved.getStatus(),
                saved.getBookedAt()
        );
        eventProducer.publishAfterCommit(event);

        return new TicketResponse(
                saved.getId(),
                saved.getUserId(),
                user.username(),
                saved.getBusNumber(),
                saved.getSource(),
                saved.getDestination(),
                saved.getSeatNumber(),
                saved.getStatus(),
                saved.getBookedAt()
        );
    }
}