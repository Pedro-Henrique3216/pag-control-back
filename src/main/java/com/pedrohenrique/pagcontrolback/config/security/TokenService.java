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
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;
    private static final String ISSUER = "pagcontrol";

    public String generateToken(String email, UUID userId) {
        try {
            return JWT.create()
                    .withSubject(email)
                    .withClaim("id", userId.toString())
                    .withIssuer("pagcontrol")
                    .withExpiresAt(generateExpirationDate())
                    .sign(Algorithm.HMAC256(secret));
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating token", exception);
        }
    }

    public String generateTokenToEmailConfirmation(UUID userId) {
        try {
            return JWT.create()
                    .withClaim("id", userId.toString())
                    .withIssuer("pagcontrol")
                    .withExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS).atOffset(ZoneOffset.of("-03:00")).toInstant())
                    .sign(Algorithm.HMAC256(secret));
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating token", exception);
        }
    }

    public String generateTokenToForgotPassword(String email) {
        try {
            return JWT.create()
                    .withSubject(email)
                    .withClaim("type", "FORGOT_PASSWORD")
                    .withIssuer(ISSUER)
                    .withExpiresAt(generateExpirationDate(3, ChronoUnit.HOURS))
                    .sign(Algorithm.HMAC256(secret));
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating token", exception);
        }
    }

    public UUID getUserId(String token) {
        try {
            return UUID.fromString(
                    JWT.require(Algorithm.HMAC256(secret))
                            .withIssuer("pagcontrol")
                            .build()
                            .verify(token)
                            .getClaim("id")
                            .asString()
            );
        } catch (TokenExpiredException e) {
            throw new ExpiredTokenException(e.getMessage());
        } catch (JWTVerificationException exception) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    public String validateTokenToForgotPassword(String token) {
        return verifyToken(token, "FORGOT_PASSWORD").getSubject();
    }

    private DecodedJWT verifyToken(String token, String type) {
        try {
            return JWT.require(Algorithm.HMAC256(secret))
                    .withIssuer(ISSUER)
                    .withClaim("type", type)
                    .build()
                    .verify(token);

        } catch (TokenExpiredException e) {
            throw new ExpiredTokenException(e.getMessage());
        } catch (JWTVerificationException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    private Instant generateExpirationDate(){
        return LocalDateTime.now().plusDays(5).toInstant(ZoneOffset.of("-03:00"));
    }

    private Instant generateExpirationDate(int quantityPlus, ChronoUnit chronoUnit){
        return Instant.now().plus(quantityPlus, chronoUnit);
    }
}
