package com.pedrohenrique.pagcontrolback.services;

import com.pedrohenrique.pagcontrolback.exceptions.InvalidTokenException;
import com.pedrohenrique.pagcontrolback.model.OneTimeToken;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import com.pedrohenrique.pagcontrolback.repositories.OneTimeTokenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OneTimeTokenServiceTest {

    @Mock
    private OneTimeTokenRepository repository;

    @InjectMocks
    private OneTimeTokenService oneTimeTokenService;

    @Test
    void shouldRegisterTokenWithSha256Hash() throws Exception {
        String token = "generated-token";

        oneTimeTokenService.register(
                token,
                TokenType.FORGOT_PASSWORD
        );

        ArgumentCaptor<OneTimeToken> captor =
                ArgumentCaptor.forClass(OneTimeToken.class);

        verify(repository).save(captor.capture());

        OneTimeToken savedToken = captor.getValue();

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        String expectedHash = HexFormat.of().formatHex(
                digest.digest(token.getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(expectedHash, savedToken.getTokenHash());
        assertNotEquals(token, savedToken.getTokenHash());
        assertEquals(TokenType.FORGOT_PASSWORD, savedToken.getType());
    }

    @Test
    void shouldConsumeTokenSuccessfully() {
        String token = "generated-token";

        when(repository.consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        )).thenReturn(1);

        assertDoesNotThrow(() ->
                oneTimeTokenService.consume(
                        token,
                        TokenType.FORGOT_PASSWORD
                )
        );

        verify(repository).consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        );
    }

    @Test
    void shouldThrowExceptionWhenTokenDoesNotExist() {
        String token = "invalid-token";

        when(repository.consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        )).thenReturn(0);

        assertThrows(
                InvalidTokenException.class,
                () -> oneTimeTokenService.consume(
                        token,
                        TokenType.FORGOT_PASSWORD
                )
        );

        verify(repository).consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        );
    }

    @Test
    void shouldThrowExceptionWhenTokenWasAlreadyUsed() {
        String token = "already-used-token";

        when(repository.consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        )).thenReturn(0);

        assertThrows(
                InvalidTokenException.class,
                () -> oneTimeTokenService.consume(
                        token,
                        TokenType.FORGOT_PASSWORD
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenTokenTypeIsDifferent() {
        String token = "generated-token";

        when(repository.consume(
                anyString(),
                eq(TokenType.EMAIL_CONFIRMATION),
                any(Instant.class)
        )).thenReturn(0);

        assertThrows(
                InvalidTokenException.class,
                () -> oneTimeTokenService.consume(
                        token,
                        TokenType.EMAIL_CONFIRMATION
                )
        );
    }

    @Test
    void shouldHashSameTokenConsistently() {
        String token = "generated-token";

        when(repository.consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        )).thenReturn(1);

        oneTimeTokenService.consume(
                token,
                TokenType.FORGOT_PASSWORD
        );

        ArgumentCaptor<String> hashCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(repository).consume(
                hashCaptor.capture(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        );

        String firstHash = hashCaptor.getValue();

        reset(repository);

        when(repository.consume(
                anyString(),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        )).thenReturn(1);

        oneTimeTokenService.consume(
                token,
                TokenType.FORGOT_PASSWORD
        );

        verify(repository).consume(
                eq(firstHash),
                eq(TokenType.FORGOT_PASSWORD),
                any(Instant.class)
        );
    }
}
