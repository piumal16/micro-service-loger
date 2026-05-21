package com.connectflow.logging.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.connectflow.logging.config.LoggingConfiguration;
import com.connectflow.logging.dto.LogRequest;
import com.connectflow.logging.util.LogFileManager;
import com.connectflow.logging.util.LogPathResolver;

@Service
public class LogService {
    private static final Logger logger = LoggerFactory.getLogger(LogService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final LogPathResolver pathResolver;
    private final LogFileManager fileManager;
    private final LoggingConfiguration config;

    public LogService(LogPathResolver pathResolver, LogFileManager fileManager, 
                     LoggingConfiguration config) {
        this.pathResolver = pathResolver;
        this.fileManager = fileManager;
        this.config = config;
    }

    /**
     * Write a log entry to the module's log file
     */
    public void writeLog(String moduleName, LogRequest logRequest) {
        pathResolver.ensureDirectoriesExist(moduleName);
        
        String timestamp = java.time.LocalDateTime.now().toString();
        String logEntry = String.format("[%s] [%s] %s - %s", 
            timestamp, logRequest.getLevel(), logRequest.getMessage(), 
            logRequest.getDetails() != null ? logRequest.getDetails() : "");
        
        String logFilePath = pathResolver.getCurrentLogFilePath(moduleName);
        fileManager.writeLog(logFilePath, logEntry);
        
        // Check if rotation is needed
        if (fileManager.getFileSize(logFilePath) > config.getMaxFileSize()) {
            rotateLog(moduleName, logFilePath);
        }
    }

    /**
     * Rotate log file when size exceeds limit
     */
    private void rotateLog(String moduleName, String logFilePath) {
        try {
            String archivePath = pathResolver.getModuleArchivePath(moduleName);
            String archiveFileName = pathResolver.getArchiveFileName(moduleName, LocalDate.now());
            fileManager.archiveLog(logFilePath, archivePath + "/" + archiveFileName);
            
            // Clear current log file
            fileManager.deleteFile(logFilePath);
            logger.info("Log rotated for module: {}", moduleName);
        } catch (Exception e) {
            logger.error("Error rotating log for module: {}", moduleName, e);
        }
    }

    /**
     * Read current log file for a module
     */
    public String readCurrentLog(String moduleName, int limit) {
        pathResolver.ensureDirectoriesExist(moduleName);
        String logFilePath = pathResolver.getCurrentLogFilePath(moduleName);
        return fileManager.readLog(logFilePath, limit);
    }

    /**
     * List all archived logs for a module
     */
    public List<String> listArchivedLogs(String moduleName) {
        String archivePath = pathResolver.getModuleArchivePath(moduleName);
        return fileManager.listLogFiles(archivePath);
    }

    /**
     * Search logs by keyword
     */
    public List<String> searchLogs(String moduleName, String keyword) {
        String logFilePath = pathResolver.getCurrentLogFilePath(moduleName);
        return fileManager.searchInLog(logFilePath, keyword);
    }
}
