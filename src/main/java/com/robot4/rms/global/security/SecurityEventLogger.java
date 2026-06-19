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

    // CRLF_INJECTION_LOGS: 모든 외부 입력값을 s()로 sanitize 후 로그 출력

    public void loginSuccess(String loginId, String ip) {
        log.info("[SECURITY][LOGIN_SUCCESS] loginId={}, ip={}", s(loginId), s(ip));
    }

    public void loginFailed(String loginId, String ip, int failedCount) {
        log.warn("[SECURITY][LOGIN_FAILED] loginId={}, ip={}, failedCount={}", s(loginId), s(ip), failedCount);
    }

    public void accountLocked(String loginId, String ip) {
        log.warn("[SECURITY][ACCOUNT_LOCKED] 계정 잠금 발생. loginId={}, ip={}", s(loginId), s(ip));
    }

    public void tokenInvalid(String uri, String ip) {
        log.warn("[SECURITY][TOKEN_INVALID] uri={}, ip={}", s(uri), s(ip));
    }

    public void accessDenied(String loginId, String uri) {
        log.warn("[SECURITY][ACCESS_DENIED] loginId={}, uri={}", s(loginId), s(uri));
    }

    public void rateLimitExceeded(String ip) {
        log.warn("[SECURITY][RATE_LIMIT_EXCEEDED] ip={}", s(ip));
    }

    public void fileUploadRejected(String loginId, String fileName, String reason) {
        log.warn("[SECURITY][FILE_UPLOAD_REJECTED] loginId={}, fileName={}, reason={}", s(loginId), s(fileName), s(reason));
    }

    public void refreshTokenReused(Long accountId, String ip) {
        // CRLF_INJECTION_LOGS: ip는 외부 입력이므로 s()로 sanitize
        log.error("[SECURITY][REFRESH_TOKEN_REUSE] 토큰 재사용 의심. accountId={}, ip={}", accountId, s(ip));
    }

    /**
     * CRLF_INJECTION_LOGS 방어 — 외부 수신 문자열을 로그에 출력하기 전에 개행/탭 문자를 '_'로 치환.
     */
    private String s(String input) {
        if (input == null) return "";
        return input.replaceAll("[\r\n\t]", "_");
    }
}