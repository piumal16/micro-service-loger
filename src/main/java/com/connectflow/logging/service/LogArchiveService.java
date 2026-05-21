package com.connectflow.logging.service;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.connectflow.logging.util.LogFileManager;
import com.connectflow.logging.util.LogPathResolver;
import com.connectflow.logging.config.LoggingConfiguration;
import java.io.File;
import java.time.LocalDate;

@Service
public class LogArchiveService {
    private static final Logger logger = LoggerFactory.getLogger(LogArchiveService.class);

    private final LogFileManager fileManager;
    private final LogPathResolver pathResolver;
    private final LoggingConfiguration config;

    public LogArchiveService(LogFileManager fileManager, LogPathResolver pathResolver,
                            LoggingConfiguration config) {
        this.fileManager = fileManager;
        this.pathResolver = pathResolver;
        this.config = config;
    }

    /**
     * Archive log file for a specific module
     */
    public void archiveModuleLog(String moduleName, String logFileName) {
        String sourceFilePath = pathResolver.getModuleLogPath(moduleName) + "/" + logFileName;
        String archiveFileName = logFileName.replace(".log", "") + "-" + moduleName + ".zip";
        String archiveFilePath = pathResolver.getModuleArchivePath(moduleName) + "/" + archiveFileName;
        
        try {
            fileManager.archiveLog(sourceFilePath, archiveFilePath);
            logger.info("Archived log file: {} for module: {}", logFileName, moduleName);
        } catch (Exception e) {
            logger.error("Error archiving log for module: {}", moduleName, e);
        }
    }

    /**
     * Scheduled task to archive old logs (runs daily at 2 AM)
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void archiveOldLogs() {
        logger.info("Starting scheduled log archival task");
        
        // Get all modules from base path
        File baseDir = new File(config.getBasePath());
        if (baseDir.exists() && baseDir.isDirectory()) {
            File[] modules = baseDir.listFiles(File::isDirectory);
            if (modules != null) {
                for (File moduleDir : modules) {
                    String moduleName = moduleDir.getName();
                    if (!moduleName.equals("archive")) {
                        archiveModuleLogs(moduleName);
                    }
                }
            }
        }
    }

    /**
     * Archive all logs in a module
     */
    private void archiveModuleLogs(String moduleName) {
        String logPath = pathResolver.getModuleLogPath(moduleName);
        File logDir = new File(logPath);
        
        if (logDir.exists()) {
            File[] logFiles = logDir.listFiles((d, name) -> name.endsWith(".log"));
            if (logFiles != null) {
                for (File logFile : logFiles) {
                    archiveModuleLog(moduleName, logFile.getName());
                }
            }
        }
    }
}
