package com.pedrohenrique.pagcontrolback.config.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.pedrohenrique.pagcontrolback.exceptions.ExpiredTokenException;
import com.pedrohenrique.pagcontrolback.exceptions.InvalidTokenException;
import com.pedrohenrique.pagcontrolback.exceptions.TokenGenerationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class TokenService {

    private final String secret;
    private static final String ISSUER = "PAGCONTROL";
    private static final String ACCESS = "ACCESS";
    private static final String EMAIL_CONFIRMATION = "EMAIL_CONFIRMATION";
    private static final String FORGOT_PASSWORD = "FORGOT_PASSWORD";

    public TokenService(
            @Value("${api.security.token.secret}") String secret
    ) {
        this.secret = secret;
    }

    public String generateToken(UUID userId) {
        try {
            return JWT.create()
                    .withSubject(userId.toString())
                    .withClaim("type", ACCESS)
                    .withIssuer(ISSUER)
                    .withExpiresAt(generateExpirationDate(5, ChronoUnit.DAYS))
                    .sign(Algorithm.HMAC256(secret));
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating token", exception);
        }
    }

    public String generateTokenToEmailConfirmation(UUID userId) {
        try {
            return JWT.create()
                    .withSubject(userId.toString())
                    .withClaim("type", EMAIL_CONFIRMATION)
                    .withIssuer(ISSUER)
                    .withExpiresAt(generateExpirationDate(24, ChronoUnit.HOURS))
                    .sign(Algorithm.HMAC256(secret));
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating token", exception);
        }
    }

    public String generateTokenToForgotPassword(String email) {
        try {
            return JWT.create()
                    .withSubject(email)
                    .withClaim("type", FORGOT_PASSWORD)
                    .withIssuer(ISSUER)
                    .withExpiresAt(generateExpirationDate(3, ChronoUnit.HOURS))
                    .sign(Algorithm.HMAC256(secret));
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating token", exception);
        }
    }

    public String validateAccessToken(String token) {
        return verifyToken(token, ACCESS).getSubject();
    }

    public String validateEmailConfirmationToken(String token) {
        return verifyToken(token, EMAIL_CONFIRMATION).getSubject();
    }

    public String validateTokenToForgotPassword(String token) {
        return verifyToken(token, FORGOT_PASSWORD).getSubject();
    }

    private DecodedJWT verifyToken(String token, String type) {
        try {
            return JWT.require(Algorithm.HMAC256(secret))
                    .withIssuer(ISSUER)
                    .withClaim("type", type)
                    .build()
                    .verify(token);

        } catch (TokenExpiredException e) {
            throw new ExpiredTokenException("Token expired");
        } catch (JWTVerificationException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    private Instant generateExpirationDate(int quantityPlus, ChronoUnit chronoUnit){
        return Instant.now().plus(quantityPlus, chronoUnit);
    }
}
