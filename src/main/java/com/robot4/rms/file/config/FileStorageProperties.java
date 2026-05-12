package com.robot4.rms.file.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "rms.file")
public class FileStorageProperties {

    private String defaultBasePath;

    private Map<String, String> basePaths = new HashMap<>();

    public String getDefaultBasePath() {
        return defaultBasePath;
    }

    public void setDefaultBasePath(String defaultBasePath) {
        this.defaultBasePath = defaultBasePath;
    }

    public Map<String, String> getBasePaths() {
        return basePaths;
    }

    public void setBasePaths(Map<String, String> basePaths) {
        this.basePaths = basePaths;
    }
}