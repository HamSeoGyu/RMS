package com.robot4.rms.global.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.robot4.rms.global.response.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A04 (Insecure Design) — 로그인 엔드포인트 Rate Limiting
 *
 * IP당 1분에 최대 10회 요청. 초과 시 429 Too Many Requests 반환.
 * 운영에서는 Redis 기반 분산 카운터로 교체 권장.
 */
@Slf4j
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH    = "/api/auth/login";
    private static final int    MAX_ATTEMPTS  = 10;
    private static final long   WINDOW_MILLIS = 60_000L; // 1분

    private final ConcurrentHashMap<String, AttemptBucket> buckets =
            new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (!LOGIN_PATH.equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = resolveClientIp(request);
        AttemptBucket bucket = buckets.computeIfAbsent(clientIp, k -> new AttemptBucket());

        if (!bucket.tryAcquire()) {
            // CRLF_INJECTION_LOGS: 클라이언트 IP는 외부 입력이므로 s()로 sanitize
            log.warn("[RATE LIMIT] 로그인 시도 초과. ip={}", s(clientIp));
            writeRateLimitResponse(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void writeRateLimitResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String body = objectMapper.writeValueAsString(
                ApiResponse.fail("요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")
        );

        response.getWriter().write(body);
    }

    /**
     * CRLF_INJECTION_LOGS 방어 — 외부 수신 문자열을 로그에 출력하기 전에 개행/탭 문자를 '_'로 치환.
     */
    private String s(String input) {
        if (input == null) return "";
        return input.replaceAll("[\r\n\t]", "_");
    }

    /** IP별 슬라이딩 윈도우 카운터 */
    private static class AttemptBucket {

        private final AtomicInteger count = new AtomicInteger(0);
        private volatile long windowStart = System.currentTimeMillis();

        synchronized boolean tryAcquire() {
            long now = System.currentTimeMillis();

            if (now - windowStart > WINDOW_MILLIS) {
                count.set(0);
                windowStart = now;
            }

            return count.incrementAndGet() <= MAX_ATTEMPTS;
        }
    }
}