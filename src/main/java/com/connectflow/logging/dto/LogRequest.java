package com.connectflow.logging.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LogRequest {
    private String level; // INFO, WARN, ERROR, DEBUG
    private String message;
    private String details;
}
