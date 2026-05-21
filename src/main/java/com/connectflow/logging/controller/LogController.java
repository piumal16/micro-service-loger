package com.connectflow.logging.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.connectflow.logging.dto.LogRequest;
import com.connectflow.logging.dto.LogResponse;
import com.connectflow.logging.dto.LogStatsResponse;
import com.connectflow.logging.service.LogService;
import com.connectflow.logging.service.LogArchiveService;
import com.connectflow.logging.service.LogCleanupService;
import com.connectflow.logging.util.LogFileManager;
import com.connectflow.logging.util.LogPathResolver;

@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins = "*")
public class LogController {

    private final LogService logService;
    private final LogArchiveService archiveService;
    private final LogCleanupService cleanupService;
    private final LogPathResolver pathResolver;
    private final LogFileManager fileManager;

    public LogController(LogService logService, LogArchiveService archiveService,
                        LogCleanupService cleanupService, LogPathResolver pathResolver,
                        LogFileManager fileManager) {
        this.logService = logService;
        this.archiveService = archiveService;
        this.cleanupService = cleanupService;
        this.pathResolver = pathResolver;
        this.fileManager = fileManager;
    }

    /**
     * Write a log entry
     */
    @PostMapping("/{moduleName}")
    public ResponseEntity<?> writeLog(@PathVariable String moduleName, 
                                      @RequestBody LogRequest logRequest) {
        logService.writeLog(moduleName, logRequest);
        return ResponseEntity.ok(Map.of("message", "Log entry written successfully"));
    }

    /**
     * Read current logs for a module
     */
    @GetMapping("/{moduleName}")
    public ResponseEntity<LogResponse> readCurrentLogs(@PathVariable String moduleName,
                                                       @RequestParam(defaultValue = "100") int limit) {
        String content = logService.readCurrentLog(moduleName, limit);
        LogResponse response = new LogResponse(moduleName, 
            java.time.LocalDateTime.now().toString(), 
            content, 
            content.split("\n").length);
        return ResponseEntity.ok(response);
    }

    /**
     * List archived logs for a module
     */
    @GetMapping("/{moduleName}/archived")
    public ResponseEntity<?> listArchivedLogs(@PathVariable String moduleName) {
        List<String> archivedLogs = logService.listArchivedLogs(moduleName);
        return ResponseEntity.ok(Map.of("moduleName", moduleName, "archivedLogs", archivedLogs));
    }

    /**
     * Search logs by keyword
     */
    @GetMapping("/{moduleName}/search")
    public ResponseEntity<?> searchLogs(@PathVariable String moduleName,
                                       @RequestParam String keyword) {
        List<String> results = logService.searchLogs(moduleName, keyword);
        return ResponseEntity.ok(Map.of(
            "moduleName", moduleName,
            "keyword", keyword,
            "results", results,
            "count", results.size()
        ));
    }

    /**
     * Get log statistics for a module
     */
    @GetMapping("/{moduleName}/stats")
    public ResponseEntity<LogStatsResponse> getLogStats(@PathVariable String moduleName) {
        String logPath = pathResolver.getModuleLogPath(moduleName);
        String archivePath = pathResolver.getModuleArchivePath(moduleName);
        
        List<String> currentFiles = fileManager.listLogFiles(logPath);
        List<String> archivedFiles = fileManager.listLogFiles(archivePath);
        
        long currentSize = currentFiles.stream()
            .mapToLong(f -> fileManager.getFileSize(logPath + "/" + f))
            .sum();
        
        long archivedSize = archivedFiles.stream()
            .mapToLong(f -> fileManager.getFileSize(archivePath + "/" + f))
            .sum();
        
        LogStatsResponse stats = new LogStatsResponse(moduleName, currentSize, archivedSize,
            currentFiles.size(), archivedFiles.size(), currentFiles, archivedFiles);
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Archive current logs
     */
    @PostMapping("/{moduleName}/archive")
    public ResponseEntity<?> archiveCurrentLogs(@PathVariable String moduleName) {
        archiveService.archiveModuleLogs(moduleName);
        return ResponseEntity.ok(Map.of("message", "Logs archived successfully"));
    }

    /**
     * Cleanup old logs
     */
    @PostMapping("/{moduleName}/cleanup")
    public ResponseEntity<?> cleanupLogs(@PathVariable String moduleName) {
        cleanupService.cleanupModuleLogs(moduleName);
        return ResponseEntity.ok(Map.of("message", "Old logs cleaned up successfully"));
    }

    /**
     * Health check for logging service
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of("status", "Logging service is healthy"));
    }
}
