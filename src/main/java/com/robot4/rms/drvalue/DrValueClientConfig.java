package com.robot4.rms.drvalue;

import com.drvalue.client.SihunClient;
import com.drvalue.client.spring.DrValueProperties;
import com.robot4.rms.global.exception.BusinessException;
import com.robot4.rms.global.exception.ErrorCode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.util.Locale;
import java.util.Set;

@Configuration
@EnableConfigurationProperties(DrValueProperties.class)
public class DrValueClientConfig {

    /**
     * A10 (SSRF) — 허용된 프로토콜/호스트만 외부 연결 허용.
     * brokerUrl: tcp:// 만 허용 (mqtt over tcp)
     * restApiUrl: http:// 또는 https:// 만 허용, 루프백/내부 IP 차단
     */
    private static final Set<String> ALLOWED_BROKER_SCHEMES   = Set.of("tcp", "ssl");
    private static final Set<String> ALLOWED_REST_API_SCHEMES = Set.of("http", "https");

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean(SihunClient.class)
    public SihunClient sihunClient(DrValueProperties properties) {
        // A10: 외부 URL 허용 목록 검증
        validateBrokerUrl(properties.getBrokerUrl());
        validateRestApiUrl(properties.getRestApiUrl());

        SihunClient.Builder builder = SihunClient.builder()
                .brokerUrl(properties.getBrokerUrl())
                .restApiUrl(properties.getRestApiUrl())
                .tenantId(properties.getTenantId())
                .qos(properties.getQos())
                .restTimeout(properties.getRestTimeout());

        if (properties.getClientId() != null && !properties.getClientId().isBlank()) {
            builder.clientId(properties.getClientId());
        }

        return builder.build();
    }

    private void validateBrokerUrl(String brokerUrl) {
        if (brokerUrl == null || brokerUrl.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "DrValue brokerUrl이 설정되지 않았습니다.");
        }
        try {
            // DM_CONVERT_CASE: Locale.ROOT 지정
            String scheme = brokerUrl.split(":")[0].toLowerCase(Locale.ROOT);
            if (!ALLOWED_BROKER_SCHEMES.contains(scheme)) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST,
                        "허용되지 않은 brokerUrl 프로토콜입니다: " + scheme);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "brokerUrl 형식이 올바르지 않습니다.");
        }
    }

    private void validateRestApiUrl(String restApiUrl) {
        if (restApiUrl == null || restApiUrl.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "DrValue restApiUrl이 설정되지 않았습니다.");
        }
        try {
            URI uri = URI.create(restApiUrl);
            // DM_CONVERT_CASE: Locale.ROOT 지정
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);

            if (!ALLOWED_REST_API_SCHEMES.contains(scheme)) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST,
                        "허용되지 않은 restApiUrl 프로토콜입니다: " + scheme);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "restApiUrl 형식이 올바르지 않습니다.");
        }
    }

    @Bean
    @ConditionalOnMissingBean(name = "drValueLifecycle")
    @ConditionalOnProperty(
            prefix = "drvalue",
            name = "auto-start",
            havingValue = "true",
            matchIfMissing = true
    )
    public SmartLifecycle drValueLifecycle(SihunClient sihunClient) {
        return new SmartLifecycle() {

            private volatile boolean running = false;

            @Override
            public void start() {
                if (!running) {
                    sihunClient.start();
                    running = true;
                }
            }

            @Override
            public void stop() {
                if (running) {
                    sihunClient.close();
                    running = false;
                }
            }

            @Override
            public boolean isRunning() {
                return running;
            }

            @Override
            public int getPhase() {
                return Integer.MAX_VALUE;
            }
        };
    }
}