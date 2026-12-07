package com.online.ticketbooking.service;

import com.online.ticketbooking.dto.request.UserRequest;
import com.online.ticketbooking.dto.response.UserResponse;
import com.online.ticketbooking.entity.UserDetails;
import com.online.ticketbooking.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists: " + request.email());
        }

        UserDetails user = new UserDetails();
        user.setUsername(request.username());
        user.setEmail(request.email());

        UserDetails savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getCreatedAt()
        );
    }
}

