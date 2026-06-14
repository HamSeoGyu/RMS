package com.robot4.rms.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * A03 (Injection) — CORS 명시적 화이트리스트 설정
 *
 * allowedOrigins에 실제 운영/개발 프론트엔드 도메인만 등록.
 * wildcard(*) 사용 금지 — 인증된 요청에 취약.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // 허용할 Origin 명시 (운영 배포 시 실제 도메인으로 교체)
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "http://101.79.16.88:3000"
        ));

        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "DELETE", "OPTIONS"));

        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With"
        ));

        // Authorization 헤더를 클라이언트에서 읽을 수 있도록 노출
        config.setExposedHeaders(List.of("Authorization"));

        config.setAllowCredentials(true);

        // Preflight 캐시 시간 (초)
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        return source;
    }
}
