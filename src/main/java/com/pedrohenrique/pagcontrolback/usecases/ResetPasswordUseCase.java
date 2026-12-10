package com.pedrohenrique.pagcontrolback.usecases;

import com.pedrohenrique.pagcontrolback.ValueObjects.Password;
import com.pedrohenrique.pagcontrolback.config.security.TokenService;
import com.pedrohenrique.pagcontrolback.exceptions.InvalidTokenException;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.model.User;
import com.pedrohenrique.pagcontrolback.repositories.UserRepository;
import com.pedrohenrique.pagcontrolback.services.OneTimeTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResetPasswordUseCase {

    private final UserRepository userRepository;
    private final OneTimeTokenService oneTimeTokenService;
    private final TokenService tokenService;
    private final PasswordEncoder encoder;

    public ResetPasswordUseCase(
            UserRepository userRepository,
            OneTimeTokenService oneTimeTokenService,
            TokenService tokenService,
            PasswordEncoder encoder
    ) {
        this.userRepository = userRepository;
        this.oneTimeTokenService = oneTimeTokenService;
        this.tokenService = tokenService;
        this.encoder = encoder;
    }

    @Transactional
    public void resetPassword(String token, String password) {

        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("token invalid");
        }

        Password passwordVerified = new Password(password);

        String email = tokenService.validateTokenToForgotPassword(token);

        oneTimeTokenService.consume(
                token,
                TokenType.FORGOT_PASSWORD
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new InvalidTokenException("token invalid")
                );

        user.setPassword(
                encoder.encode(passwordVerified.value())
        );
    }
}
