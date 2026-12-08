package com.online.service.bus.repo;


import com.online.service.bus.entity.BusTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BusTicketRepository extends JpaRepository<BusTicket, Long> {
    List<BusTicket> findByUserId(Long userId);
}

