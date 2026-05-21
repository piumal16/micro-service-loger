package com.connectflow.logging.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class LogStatsResponse {
    private String moduleName;
    private long currentLogSizeBytes;
    private long totalArchivedSizeBytes;
    private int currentLogFiles;
    private int archivedLogFiles;
    private List<String> currentFiles;
    private List<String> archivedFiles;
}
