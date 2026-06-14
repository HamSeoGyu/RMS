package com.robot4.rms.global.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * A09 (Security Logging and Monitoring Failures) — 보안 이벤트 구조화 로깅
 *
 * 모든 보안 관련 이벤트를 "[SECURITY]" prefix로 구조화해 기록.
 * 운영 환경에서 SIEM/ELK로 수집 시 이 prefix로 필터링 가능.
 */
@Slf4j
@Component
public class SecurityEventLogger {

    public void loginSuccess(String loginId, String ip) {
        log.info("[SECURITY][LOGIN_SUCCESS] loginId={}, ip={}", loginId, ip);
    }

    public void loginFailed(String loginId, String ip, int failedCount) {
        log.warn("[SECURITY][LOGIN_FAILED] loginId={}, ip={}, failedCount={}", loginId, ip, failedCount);
    }

    public void accountLocked(String loginId, String ip) {
        log.warn("[SECURITY][ACCOUNT_LOCKED] 계정 잠금 발생. loginId={}, ip={}", loginId, ip);
    }

    public void tokenInvalid(String uri, String ip) {
        log.warn("[SECURITY][TOKEN_INVALID] uri={}, ip={}", uri, ip);
    }

    public void accessDenied(String loginId, String uri) {
        log.warn("[SECURITY][ACCESS_DENIED] loginId={}, uri={}", loginId, uri);
    }

    public void rateLimitExceeded(String ip) {
        log.warn("[SECURITY][RATE_LIMIT_EXCEEDED] ip={}", ip);
    }

    public void fileUploadRejected(String loginId, String fileName, String reason) {
        log.warn("[SECURITY][FILE_UPLOAD_REJECTED] loginId={}, fileName={}, reason={}", loginId, fileName, reason);
    }

    public void refreshTokenReused(Long accountId, String ip) {
        log.error("[SECURITY][REFRESH_TOKEN_REUSE] 토큰 재사용 의심. accountId={}, ip={}", accountId, ip);
    }
}
