package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.config.security.TokenService;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.services.EmailService;
import com.pedrohenrique.pagcontrolback.services.OneTimeTokenService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForgotPasswordUseCaseTest {

    @Mock
    private TokenService tokenService;

    @Mock
    private OneTimeTokenService oneTimeTokenService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private ForgotPasswordUseCase forgotPasswordUseCase;

    @Test
    void shouldGenerateRegisterAndSendForgotPasswordToken() throws MessagingException {
        String email = "user@email.com";
        String token = "generated-token";

        when(tokenService.generateTokenToForgotPassword(email))
                .thenReturn(token);

        assertDoesNotThrow(() -> forgotPasswordUseCase.forgotPassword(email));

        InOrder inOrder = inOrder(
                tokenService,
                oneTimeTokenService,
                emailService
        );

        inOrder.verify(tokenService)
                .generateTokenToForgotPassword(email);

        inOrder.verify(oneTimeTokenService)
                .register(token, TokenType.FORGOT_PASSWORD);

        inOrder.verify(emailService)
                .sendForgotPasswordEmail(email, token);

        verifyNoMoreInteractions(
                tokenService,
                oneTimeTokenService,
                emailService
        );
    }

    @Test
    void shouldThrowExceptionWhenEmailIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> forgotPasswordUseCase.forgotPassword(null)
        );

        verifyNoInteractions(
                tokenService,
                oneTimeTokenService,
                emailService
        );
    }

    @Test
    void shouldThrowExceptionWhenEmailIsBlank() {
        assertThrows(
                IllegalArgumentException.class,
                () -> forgotPasswordUseCase.forgotPassword(" ")
        );

        verifyNoInteractions(
                tokenService,
                oneTimeTokenService,
                emailService
        );
    }

    @Test
    void shouldPropagateMessagingExceptionWhenEmailSendingFails() throws MessagingException {
        String email = "user@email.com";
        String token = "generated-token";

        when(tokenService.generateTokenToForgotPassword(email))
                .thenReturn(token);

        doThrow(new MessagingException("Email sending failed"))
                .when(emailService)
                .sendForgotPasswordEmail(email, token);

        assertThrows(
                MessagingException.class,
                () -> forgotPasswordUseCase.forgotPassword(email)
        );

        verify(tokenService)
                .generateTokenToForgotPassword(email);

        verify(oneTimeTokenService)
                .register(token, TokenType.FORGOT_PASSWORD);

        verify(emailService)
                .sendForgotPasswordEmail(email, token);
    }
}
