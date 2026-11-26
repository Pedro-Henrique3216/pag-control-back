package com.pedrohenrique.pagcontrolback.usecases;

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
class GetAuthenticatedUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GetAuthenticatedUserUseCase getAuthenticatedUserUseCase;

    @Test
    void shouldReturnAuthenticatedUserSuccessfully() {
        UUID userId = UUID.randomUUID();
        User user = mock(User.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        User result = getAuthenticatedUserUseCase.getAuthenticatedUser(userId);

        assertNotNull(result);
        assertEquals(user, result);

        verify(userRepository).findById(userId);
    }

    @Test
    void shouldThrowExceptionWhenUserIdIsNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> getAuthenticatedUserUseCase.getAuthenticatedUser(null)
        );

        assertEquals("user id cannot be null", exception.getMessage());

        verify(userRepository, never()).findById(any());
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> getAuthenticatedUserUseCase.getAuthenticatedUser(userId)
        );

        assertEquals("user not found", exception.getMessage());

        verify(userRepository).findById(userId);
    }
}