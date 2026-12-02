package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.exceptions.UserNotFoundException;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetAuthenticatedUserUseCase {

    private final UserRepository userRepository;

    public GetAuthenticatedUserUseCase(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    public User getAuthenticatedUser(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("user id cannot be null");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("user not found"));
    }
}
