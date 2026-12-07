package com.online.ticketbooking.repo;


import com.online.ticketbooking.entity.UserDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserDetails, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}

