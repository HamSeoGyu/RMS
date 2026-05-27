package com.robot4.rms.auth.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_token")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "refresh_token_id")
    private Long refreshTokenId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "refresh_token_value", nullable = false, length = 500)
    private String refreshTokenValue;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_yn", nullable = false, length = 1)
    private String revokedYn;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_yn", nullable = false, length = 1)
    private String deletedYn;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "active_yn", nullable = false, length = 1)
    private String activeYn;

    public static RefreshToken create(
            Long accountId,
            String refreshTokenValue,
            LocalDateTime expiresAt,
            String ipAddress,
            String userAgent
    ) {
        LocalDateTime now = LocalDateTime.now();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.accountId = accountId;
        refreshToken.refreshTokenValue = refreshTokenValue;
        refreshToken.expiresAt = expiresAt;
        refreshToken.revokedYn = "N";
        refreshToken.revokedAt = null;
        refreshToken.lastUsedAt = null;
        refreshToken.ipAddress = ipAddress;
        refreshToken.userAgent = userAgent;
        refreshToken.createdAt = now;
        refreshToken.updatedAt = now;
        refreshToken.deletedYn = "N";
        refreshToken.deletedAt = null;
        refreshToken.activeYn = "Y";

        return refreshToken;
    }

    public void markUsed() {
        this.lastUsedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void revoke() {
        this.revokedYn = "Y";
        this.revokedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isRevoked() {
        return "Y".equals(this.revokedYn);
    }

    public boolean isExpired() {
        return this.expiresAt.isBefore(LocalDateTime.now());
    }
}