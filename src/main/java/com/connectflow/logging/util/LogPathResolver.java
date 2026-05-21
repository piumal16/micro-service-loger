package com.connectflow.logging.util;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;
import com.connectflow.logging.config.LoggingConfiguration;

@Component
public class LogPathResolver {
    private final LoggingConfiguration config;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public LogPathResolver(LoggingConfiguration config) {
        this.config = config;
    }

    /**
     * Get the directory path for a specific module
     */
    public String getModuleLogPath(String moduleName) {
        return config.getBasePath() + File.separator + moduleName;
    }

    /**
     * Get the archive directory path for a specific module
     */
    public String getModuleArchivePath(String moduleName) {
        return config.getArchivePath() + File.separator + moduleName;
    }

    /**
     * Get the current log file path with today's date
     */
    public String getCurrentLogFilePath(String moduleName) {
        String logDir = getModuleLogPath(moduleName);
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        return logDir + File.separator + dateStr + ".log";
    }

    /**
     * Get archive file name for a specific date
     */
    public String getArchiveFileName(String moduleName, LocalDate date) {
        String dateStr = date.format(DATE_FORMATTER);
        return dateStr + "-" + moduleName + ".zip";
    }

    /**
     * Create necessary directories
     */
    public void ensureDirectoriesExist(String moduleName) {
        createDirectoryIfNotExists(getModuleLogPath(moduleName));
        createDirectoryIfNotExists(getModuleArchivePath(moduleName));
    }

    private void createDirectoryIfNotExists(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
