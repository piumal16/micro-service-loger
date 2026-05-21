package com.connectflow.logging.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(prefix = "app.logging")
@Getter
@Setter
public class LoggingConfiguration {
    private String basePath = "bnk";
    private String archivePath = "bnk/archive";
    private long maxFileSize = 10 * 1024 * 1024; // 10MB default
    private int retentionDays = 30;
    private String moduleName;
    private boolean compressionEnabled = true;
}
