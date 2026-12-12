package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.exceptions.InvalidPasswordException;
import com.pedrohenrique.pagcontrolback.exceptions.UserNotFoundException;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChangeUserPasswordUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private User user;

    @InjectMocks
    private ChangeUserPasswordUseCase changeUserPasswordUseCase;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    @Test
    void shouldChangeUserPasswordSuccessfully() {
        String oldPassword = "OldPassword123@";
        String newPassword = "NewPassword123@";
        String encodedOldPassword = "encodedOldPassword";
        String encodedNewPassword = "encodedNewPassword";

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(user.getPassword()).thenReturn(encodedOldPassword);
        when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);

        assertDoesNotThrow(() ->
                changeUserPasswordUseCase.changeUserPassword(
                        userId,
                        newPassword,
                        oldPassword
                )
        );

        verify(user).setPassword(encodedNewPassword);
        verify(userRepository).findById(userId);
        verify(passwordEncoder).matches(oldPassword, encodedOldPassword);
        verify(passwordEncoder).encode(newPassword);
    }

    @Test
    void shouldThrowExceptionWhenUserIdIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> changeUserPasswordUseCase.changeUserPassword(
                        null,
                        "NewPassword123@",
                        "OldPassword123@"
                )
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenOldPasswordIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> changeUserPasswordUseCase.changeUserPassword(
                        userId,
                        "NewPassword123@",
                        null
                )
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenOldPasswordIsBlank() {
        assertThrows(
                IllegalArgumentException.class,
                () -> changeUserPasswordUseCase.changeUserPassword(
                        userId,
                        "NewPassword123@",
                        " "
                )
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> changeUserPasswordUseCase.changeUserPassword(
                        userId,
                        "NewPassword123@",
                        "OldPassword123@"
                )
        );

        verify(userRepository).findById(userId);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenOldPasswordIsInvalid() {
        String oldPassword = "WrongPassword123@";
        String newPassword = "NewPassword123@";
        String encodedOldPassword = "encodedOldPassword";

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(user.getPassword()).thenReturn(encodedOldPassword);
        when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(false);

        assertThrows(
                InvalidPasswordException.class,
                () -> changeUserPasswordUseCase.changeUserPassword(
                        userId,
                        newPassword,
                        oldPassword
                )
        );

        verify(user, never()).setPassword(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }
}
