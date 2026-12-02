package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.dtos.command.UpdateUserCommand;
import com.pedrohenrique.pagcontrolback.exceptions.UserNotFoundException;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateUserProfileUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UpdateUserProfileUseCase updateUserProfileUseCase;

    @Test
    void shouldUpdateUserProfileSuccessfully() {
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);

        UpdateUserCommand command = new UpdateUserCommand(
                "Pedro Henrique",
                null,
                "pedro@email.com",
                "11999999999"
        );

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        User result = updateUserProfileUseCase.updateUser(userId, command);

        assertNotNull(result);
        assertEquals(user, result);

        verify(user).updateProfile(
                command.name(),
                command.fantasyName(),
                command.email(),
                command.phone()
        );

        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowExceptionWhenUserIdIsNull() {
        UpdateUserCommand command = mock(UpdateUserCommand.class);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> updateUserProfileUseCase.updateUser(null, command)
        );

        assertEquals("user id cannot be null", exception.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenCommandIsNull() {
        UUID userId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> updateUserProfileUseCase.updateUser(userId, null)
        );

        assertEquals("command cannot be null", exception.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        UpdateUserCommand command = mock(UpdateUserCommand.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> updateUserProfileUseCase.updateUser(userId, command)
        );

        assertEquals("user not found", exception.getMessage());

        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
    }
}