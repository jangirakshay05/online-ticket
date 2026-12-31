package com.online.service.user.repo;


import com.online.service.user.entity.UserDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserDetails, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}

