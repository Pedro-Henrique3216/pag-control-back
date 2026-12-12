package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.config.security.TokenService;
import com.pedrohenrique.pagcontrolback.exceptions.InvalidTokenException;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import com.pedrohenrique.pagcontrolback.services.OneTimeTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResetPasswordUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OneTimeTokenService oneTimeTokenService;

    @Mock
    private TokenService tokenService;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private User user;

    @InjectMocks
    private ResetPasswordUseCase resetPasswordUseCase;

    @Test
    void shouldResetPasswordSuccessfully() {
        String token = "valid-token";
        String email = "user@email.com";
        String password = "ValidPassword123!";
        String encodedPassword = "encoded-password";

        when(tokenService.validateTokenToForgotPassword(token))
                .thenReturn(email);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(encoder.encode(password))
                .thenReturn(encodedPassword);

        assertDoesNotThrow(() ->
                resetPasswordUseCase.resetPassword(token, password)
        );

        InOrder inOrder = inOrder(
                tokenService,
                oneTimeTokenService,
                userRepository,
                encoder,
                user
        );

        inOrder.verify(tokenService)
                .validateTokenToForgotPassword(token);

        inOrder.verify(oneTimeTokenService)
                .consume(token, TokenType.FORGOT_PASSWORD);

        inOrder.verify(userRepository)
                .findByEmail(email);

        inOrder.verify(encoder)
                .encode(password);

        inOrder.verify(user)
                .setPassword(encodedPassword);
    }

    @Test
    void shouldThrowExceptionWhenTokenIsNull() {
        assertThrows(
                InvalidTokenException.class,
                () -> resetPasswordUseCase.resetPassword(null, "ValidPassword123!")
        );

        verifyNoInteractions(
                tokenService,
                oneTimeTokenService,
                userRepository,
                encoder
        );
    }

    @Test
    void shouldThrowExceptionWhenTokenIsBlank() {
        assertThrows(
                InvalidTokenException.class,
                () -> resetPasswordUseCase.resetPassword(" ", "ValidPassword123!")
        );

        verifyNoInteractions(
                tokenService,
                oneTimeTokenService,
                userRepository,
                encoder
        );
    }

    @Test
    void shouldNotConsumeTokenWhenTokenValidationFails() {
        String token = "invalid-token";
        String password = "ValidPassword123!";

        when(tokenService.validateTokenToForgotPassword(token))
                .thenThrow(new InvalidTokenException("token invalid"));

        assertThrows(
                InvalidTokenException.class,
                () -> resetPasswordUseCase.resetPassword(token, password)
        );

        verify(tokenService)
                .validateTokenToForgotPassword(token);

        verifyNoInteractions(
                oneTimeTokenService,
                userRepository,
                encoder
        );
    }

    @Test
    void shouldNotUpdatePasswordWhenTokenConsumptionFails() {
        String token = "already-used-token";
        String email = "user@email.com";
        String password = "ValidPassword123!";

        when(tokenService.validateTokenToForgotPassword(token))
                .thenReturn(email);

        doThrow(new InvalidTokenException("token invalid"))
                .when(oneTimeTokenService)
                .consume(token, TokenType.FORGOT_PASSWORD);

        assertThrows(
                InvalidTokenException.class,
                () -> resetPasswordUseCase.resetPassword(token, password)
        );

        verify(tokenService)
                .validateTokenToForgotPassword(token);

        verify(oneTimeTokenService)
                .consume(token, TokenType.FORGOT_PASSWORD);

        verifyNoInteractions(userRepository, encoder);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        String token = "valid-token";
        String email = "user@email.com";
        String password = "ValidPassword123!";

        when(tokenService.validateTokenToForgotPassword(token))
                .thenReturn(email);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidTokenException.class,
                () -> resetPasswordUseCase.resetPassword(token, password)
        );

        verify(oneTimeTokenService)
                .consume(token, TokenType.FORGOT_PASSWORD);

        verify(userRepository)
                .findByEmail(email);

        verifyNoInteractions(encoder);
    }
}
