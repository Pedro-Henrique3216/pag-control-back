package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.config.security.TokenService;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.services.EmailService;
import com.pedrohenrique.pagcontrolback.services.OneTimeTokenService;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ForgotPasswordUseCase {

    private final TokenService tokenService;
    private final OneTimeTokenService oneTimeTokenService;
    private final EmailService emailService;

    public ForgotPasswordUseCase(
            TokenService tokenService,
            OneTimeTokenService oneTimeTokenService,
            EmailService emailService
    ) {
        this.tokenService = tokenService;
        this.oneTimeTokenService = oneTimeTokenService;
        this.emailService = emailService;
    }

    @Transactional(rollbackFor = MessagingException.class)
    public void forgotPassword(String email) throws MessagingException {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email cannot be blank or null");
        }

        String token = tokenService.generateTokenToForgotPassword(email);

        oneTimeTokenService.register(
                token,
                TokenType.FORGOT_PASSWORD
        );

        emailService.sendForgotPasswordEmail(
                email,
                token
        );
    }
}
