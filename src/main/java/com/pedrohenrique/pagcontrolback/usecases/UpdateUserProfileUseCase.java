package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.dtos.command.UpdateUserCommand;
import com.pedrohenrique.pagcontrolback.exceptions.UserNotFoundException;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateUserProfileUseCase {

    private final UserRepository userRepository;

    public UpdateUserProfileUseCase(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User updateUser(UUID userId, UpdateUserCommand command) {
        if (userId == null) {
            throw new IllegalArgumentException("user id cannot be null");
        }

        if (command == null) {
            throw new IllegalArgumentException("command cannot be null");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("user not found"));

        user.updateProfile(
               command.name(),
               command.fantasyName(),
               command.email(),
               command.phone()
        );

        userRepository.save(user);

        return user;
    }
}
