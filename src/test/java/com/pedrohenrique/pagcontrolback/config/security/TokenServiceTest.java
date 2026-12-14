package com.pedrohenrique.pagcontrolback.config.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.pedrohenrique.pagcontrolback.exceptions.ExpiredTokenException;
import com.pedrohenrique.pagcontrolback.exceptions.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private static final String SECRET =
            "test-secret-key-with-at-least-32-characters";

    private static final String ISSUER = "PAGCONTROL";

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService(SECRET);
    }

    @Test
    void shouldGenerateAndValidateAccessToken() {
        UUID userId = UUID.randomUUID();

        String token = tokenService.generateToken(
                userId
        );

        String subject = tokenService.validateAccessToken(token);

        assertEquals(userId.toString(), subject);
    }

    @Test
    void shouldGenerateAndValidateEmailConfirmationToken() {
        UUID userId = UUID.randomUUID();

        String token = tokenService.generateTokenToEmailConfirmation(userId);

        String subject = tokenService.validateEmailConfirmationToken(token);

        assertEquals(userId.toString(), subject);
    }

    @Test
    void shouldGenerateAndValidateForgotPasswordToken() {
        String email = "user@email.com";

        String token = tokenService.generateTokenToForgotPassword(email);

        String subject = tokenService.validateTokenToForgotPassword(token);

        assertEquals(email, subject);
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenAccessTokenIsUsedAsEmailConfirmationToken() {
        String token = tokenService.generateToken(
                UUID.randomUUID()
        );

        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateEmailConfirmationToken(token)
        );
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenAccessTokenIsUsedAsForgotPasswordToken() {
        String token = tokenService.generateToken(
                UUID.randomUUID()
        );

        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateTokenToForgotPassword(token)
        );
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenEmailConfirmationTokenIsUsedAsAccessToken() {
        String token = tokenService.generateTokenToEmailConfirmation(
                UUID.randomUUID()
        );

        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateAccessToken(token)
        );
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenForgotPasswordTokenIsUsedAsAccessToken() {
        String token = tokenService.generateTokenToForgotPassword(
                "user@email.com"
        );

        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateAccessToken(token)
        );
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenSignatureIsInvalid() {
        String token = JWT.create()
                .withSubject(UUID.randomUUID().toString())
                .withClaim("type", "ACCESS")
                .withIssuer(ISSUER)
                .sign(Algorithm.HMAC256(
                        "another-secret-key-with-at-least-32-characters"
                ));

        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateAccessToken(token)
        );
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenTokenIsMalformed() {
        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateAccessToken("invalid-token")
        );
    }

    @Test
    void shouldThrowExpiredTokenExceptionWhenTokenIsExpired() {
        String token = JWT.create()
                .withSubject(UUID.randomUUID().toString())
                .withClaim("type", "ACCESS")
                .withIssuer(ISSUER)
                .withExpiresAt(Instant.now().minusSeconds(60))
                .sign(Algorithm.HMAC256(SECRET));

        assertThrows(
                ExpiredTokenException.class,
                () -> tokenService.validateAccessToken(token)
        );
    }

    @Test
    void shouldThrowInvalidTokenExceptionWhenIssuerIsInvalid() {
        String token = JWT.create()
                .withSubject(UUID.randomUUID().toString())
                .withClaim("type", "ACCESS")
                .withIssuer("INVALID_ISSUER")
                .withExpiresAt(Instant.now().plusSeconds(300))
                .sign(Algorithm.HMAC256(SECRET));

        assertThrows(
                InvalidTokenException.class,
                () -> tokenService.validateAccessToken(token)
        );
    }
}
