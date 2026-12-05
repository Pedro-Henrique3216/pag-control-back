package com.pedrohenrique.pagcontrolback.repositories;

import com.pedrohenrique.pagcontrolback.model.OneTimeToken;
import com.pedrohenrique.pagcontrolback.model.TokenType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface OneTimeTokenRepository
        extends JpaRepository<OneTimeToken, UUID> {

    @Modifying
    @Query("""
        UPDATE OneTimeToken t
        SET t.usedAt = :now
        WHERE t.tokenHash = :tokenHash
          AND t.type = :type
          AND t.usedAt IS NULL
    """)
    int consume(
            @Param("tokenHash") String tokenHash,
            @Param("type") TokenType type,
            @Param("now") Instant now
    );
}