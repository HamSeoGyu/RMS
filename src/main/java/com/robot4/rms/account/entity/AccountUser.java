package com.robot4.rms.account.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "account_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "login_id", nullable = false, length = 50)
    private String loginId;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "account_name", nullable = false, length = 50)
    private String accountName;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "organization_type_cd", nullable = false, length = 30)
    private String organizationTypeCd;

    @Column(name = "organization_id", nullable = false)
    private Integer organizationId;

    @Column(name = "role_cd", nullable = false, length = 30)
    private String roleCd;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @Column(name = "failed_login_count", nullable = false)
    private Integer failedLoginCount;

    @Column(name = "locked_yn", nullable = false, length = 1)
    private String lockedYn;

    @Column(name = "remark")
    private String remark;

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

    /** 최대 연속 로그인 실패 허용 횟수 */
    public static final int MAX_FAILED_LOGIN_COUNT = 5;

    public void updateLastLoginAt() {
        this.lastLoginAt = LocalDateTime.now();
        this.failedLoginCount = 0;
        this.updatedAt = LocalDateTime.now();
    }

    /** 로그인 실패 시 호출 — 5회 도달 시 계정 자동 잠금 */
    public void incrementFailedLoginCount() {
        this.failedLoginCount = (this.failedLoginCount == null ? 0 : this.failedLoginCount) + 1;
        if (this.failedLoginCount >= MAX_FAILED_LOGIN_COUNT) {
            this.lockedYn = "Y";
        }
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isUsableAccount() {
        return "N".equals(this.deletedYn)
                && "Y".equals(this.activeYn)
                && "N".equals(this.lockedYn);
    }
}