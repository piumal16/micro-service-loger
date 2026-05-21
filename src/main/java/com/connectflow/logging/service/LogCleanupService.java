package com.connectflow.logging.service;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.connectflow.logging.util.LogFileManager;
import com.connectflow.logging.util.LogPathResolver;
import com.connectflow.logging.config.LoggingConfiguration;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class LogCleanupService {
    private static final Logger logger = LoggerFactory.getLogger(LogCleanupService.class);

    private final LogFileManager fileManager;
    private final LogPathResolver pathResolver;
    private final LoggingConfiguration config;

    public LogCleanupService(LogFileManager fileManager, LogPathResolver pathResolver,
                            LoggingConfiguration config) {
        this.fileManager = fileManager;
        this.pathResolver = pathResolver;
        this.config = config;
    }

    /**
     * Scheduled task to cleanup old archived logs (runs weekly on Sunday at 3 AM)
     */
    @Scheduled(cron = "0 0 3 ? * SUN")
    public void cleanupOldLogs() {
        logger.info("Starting scheduled log cleanup task");
        
        File archiveDir = new File(config.getArchivePath());
        if (archiveDir.exists() && archiveDir.isDirectory()) {
            File[] modules = archiveDir.listFiles(File::isDirectory);
            if (modules != null) {
                for (File moduleDir : modules) {
                    cleanupModuleArchives(moduleDir.getName());
                }
            }
        }
    }

    /**
     * Clean up archived logs older than retention days
     */
    private void cleanupModuleArchives(String moduleName) {
        String archivePath = pathResolver.getModuleArchivePath(moduleName);
        File archiveDir = new File(archivePath);
        
        if (archiveDir.exists()) {
            File[] zipFiles = archiveDir.listFiles((d, name) -> name.endsWith(".zip"));
            if (zipFiles != null) {
                Instant cutoffTime = Instant.now().minus(config.getRetentionDays(), ChronoUnit.DAYS);
                
                for (File zipFile : zipFiles) {
                    try {
                        FileTime fileTime = Files.getLastModifiedTime(zipFile.toPath());
                        if (fileTime.toInstant().isBefore(cutoffTime)) {
                            fileManager.deleteFile(zipFile.getAbsolutePath());
                            logger.info("Deleted old archive: {}", zipFile.getName());
                        }
                    } catch (Exception e) {
                        logger.error("Error processing archive file: {}", zipFile.getName(), e);
                    }
                }
            }
        }
    }

    /**
     * Manual cleanup of old logs for a specific module
     */
    public void cleanupModuleLogs(String moduleName) {
        cleanupModuleArchives(moduleName);
        logger.info("Completed cleanup for module: {}", moduleName);
    }
}
