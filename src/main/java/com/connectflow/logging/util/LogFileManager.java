package com.connectflow.logging.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.springframework.stereotype.Component;
import com.connectflow.logging.exception.LoggingException;

@Component
public class LogFileManager {

    /**
     * Write log entry to file
     */
    public synchronized void writeLog(String filePath, String logEntry) {
        try {
            new File(filePath).getParentFile().mkdirs();
            try (FileWriter fw = new FileWriter(filePath, true);
                 BufferedWriter bw = new BufferedWriter(fw)) {
                bw.write(logEntry);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new LoggingException("Failed to write log: " + e.getMessage(), e);
        }
    }

    /**
     * Read log file with optional limit
     */
    public String readLog(String filePath, int limit) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            
            if (limit > 0 && lines.size() > limit) {
                lines = lines.subList(lines.size() - limit, lines.size());
            }
            
            return String.join("\n", lines);
        } catch (IOException e) {
            throw new LoggingException("Failed to read log: " + e.getMessage(), e);
        }
    }

    /**
     * List all log files in a directory
     */
    public List<String> listLogFiles(String directoryPath) {
        File dir = new File(directoryPath);
        List<String> files = new ArrayList<>();
        
        if (dir.exists() && dir.isDirectory()) {
            File[] logFiles = dir.listFiles((d, name) -> name.endsWith(".log") || name.endsWith(".zip"));
            if (logFiles != null) {
                for (File file : logFiles) {
                    files.add(file.getName());
                }
            }
        }
        return files;
    }

    /**
     * Archive log file to ZIP
     */
    public void archiveLog(String sourceFilePath, String archiveFilePath) {
        try {
            File archiveDir = new File(archiveFilePath).getParentFile();
            archiveDir.mkdirs();

            try (ZipArchiveOutputStream zaos = new ZipArchiveOutputStream(
                    new FileOutputStream(archiveFilePath))) {
                
                File sourceFile = new File(sourceFilePath);
                if (sourceFile.exists()) {
                    ZipArchiveEntry entry = new ZipArchiveEntry(sourceFile.getName());
                    zaos.putArchiveEntry(entry);
                    
                    Files.copy(Paths.get(sourceFilePath), zaos);
                    zaos.closeArchiveEntry();
                }
            }
        } catch (IOException e) {
            throw new LoggingException("Failed to archive log: " + e.getMessage(), e);
        }
    }

    /**
     * Delete file
     */
    public void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            throw new LoggingException("Failed to delete file: " + e.getMessage(), e);
        }
    }

    /**
     * Get file size in bytes
     */
    public long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            return 0;
        }
    }

    /**
     * Search for keyword in log file
     */
    public List<String> searchInLog(String filePath, String keyword) {
        List<String> results = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                if (line.toLowerCase().contains(keyword.toLowerCase())) {
                    results.add(line);
                }
            }
        } catch (IOException e) {
            throw new LoggingException("Failed to search in log: " + e.getMessage(), e);
        }
        return results;
    }
}
