package com.pedrohenrique.pagcontrolback.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "one_time_tokens",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_one_time_token_hash",
                        columnNames = "token_hash"
                )
        }
)
public class OneTimeToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "token_hash", nullable = false)
    private String tokenHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TokenType type;
    private Instant usedAt;

    protected OneTimeToken() {}

    public OneTimeToken(
            String tokenHash,
            TokenType type
    ) {
        this.tokenHash = tokenHash;
        this.type = type;
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public void markAsUsed() {
        this.usedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public TokenType getType() {
        return type;
    }

    public Instant getUsedAt() {
        return usedAt;
    }
}