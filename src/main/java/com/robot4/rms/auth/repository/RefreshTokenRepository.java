package com.robot4.rms.auth.repository;

import com.robot4.rms.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByRefreshTokenValueAndDeletedYnAndActiveYn(
            String refreshTokenValue,
            String deletedYn,
            String activeYn
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update RefreshToken rt
               set rt.revokedYn = 'Y',
                   rt.revokedAt = :now,
                   rt.updatedAt = :now
             where rt.accountId = :accountId
               and rt.revokedYn = 'N'
               and rt.deletedYn = 'N'
               and rt.activeYn = 'Y'
            """)
    int revokeActiveTokensByAccountId(
            Long accountId,
            LocalDateTime now
    );
}