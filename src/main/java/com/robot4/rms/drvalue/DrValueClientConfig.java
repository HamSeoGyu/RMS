package com.robot4.rms.drvalue;

import com.drvalue.client.SihunClient;
import com.drvalue.client.spring.DrValueProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DrValueProperties.class)
public class DrValueClientConfig {

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean(SihunClient.class)
    public SihunClient sihunClient(DrValueProperties properties) {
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