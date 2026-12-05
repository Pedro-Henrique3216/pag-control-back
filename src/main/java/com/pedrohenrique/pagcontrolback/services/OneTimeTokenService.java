package com.pedrohenrique.pagcontrolback.services;

import com.pedrohenrique.pagcontrolback.exceptions.InvalidTokenException;
import com.pedrohenrique.pagcontrolback.model.OneTimeToken;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.repositories.OneTimeTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class OneTimeTokenService {

    private final OneTimeTokenRepository repository;

    public OneTimeTokenService(OneTimeTokenRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void register(
            String token,
            TokenType type
    ) {
        String tokenHash = hashToken(token);

        OneTimeToken oneTimeToken = new OneTimeToken(
                tokenHash,
                type
        );

        repository.save(oneTimeToken);
    }

    @Transactional
    public void consume(String token, TokenType type) {
        String tokenHash = hashToken(token);

        int updated = repository.consume(
                tokenHash,
                type,
                Instant.now()
        );

        if (updated != 1) {
            throw new InvalidTokenException(
                    "Token is invalid or has already been used"
            );
        }
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm not available",
                    exception
            );
        }
    }
}