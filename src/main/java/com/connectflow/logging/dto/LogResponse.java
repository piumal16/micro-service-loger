package com.connectflow.logging.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class LogResponse {
    private String moduleName;
    private String timestamp;
    private String content;
    private int lineCount;
}
