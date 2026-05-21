# Micro Service Logger - Implementation Guide

## Overview

This guide provides step-by-step instructions to integrate the Micro Service Logger into your Spring Boot microservices within the Connect Flow architecture.

## Prerequisites

- Java 17 or higher
- Spring Boot 3.2.2 or higher
- Maven 3.6.0 or higher
- Existing Spring Boot microservice project

## Installation Steps

### Step 1: Add Dependencies to Your Project

Add the following dependencies to your `pom.xml`:

```xml
<!-- File Compression for Archiving -->
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-compress</artifactId>
    <version>1.24.0</version>
</dependency>

<!-- Logback (usually already included) -->
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
</dependency>

<!-- Lombok (usually already included) -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

### Step 2: Copy Source Files

Copy all Java files from `src/main/java/com/connectflow/logging/` to your project's source directory:

```
your-service/src/main/java/com/connectflow/logging/
├── config/
│   └── LoggingConfiguration.java
├── controller/
│   └── LogController.java
├── dto/
│   ├── LogRequest.java
│   ├── LogResponse.java
│   └── LogStatsResponse.java
├── exception/
│   └── LoggingException.java
├── service/
│   ├── LogArchiveService.java
│   ├── LogCleanupService.java
│   └── LogService.java
└── util/
    ├── LogFileManager.java
    └── LogPathResolver.java
```

### Step 3: Update Application Configuration

Add the following to your `application.properties`:

```properties
# Logging Configuration
app.logging.base-path=bnk
app.logging.archive-path=bnk/archive
app.logging.max-file-size=10485760
app.logging.retention-days=30
app.logging.compression-enabled=true
app.logging.module-name=your-service-name

# Spring Logging
logging.level.root=INFO
logging.level.com.connectflow=DEBUG
logging.pattern.console=%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n
```

Or in `application.yml`:

```yaml
app:
  logging:
    base-path: bnk
    archive-path: bnk/archive
    max-file-size: 10485760
    retention-days: 30
    compression-enabled: true
    module-name: your-service-name

logging:
  level:
    root: INFO
    com.connectflow: DEBUG
  pattern:
    console: '%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n'
```

### Step 4: Enable Scheduling

Add `@EnableScheduling` to your main Spring Boot application class:

```java
package com.connectflow.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AdminServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }
}
```

## Usage

### Via REST API

#### Write a Log Entry

```bash
curl -X POST http://localhost:9185/api/logs/admin-service \
  -H "Content-Type: application/json" \
  -d '{
    "level": "INFO",
    "message": "User login attempt",
    "details": "User ID: usr_123, Status: Success"
  }'
```

#### Read Current Logs (last 50 entries)

```bash
curl "http://localhost:9185/api/logs/admin-service?limit=50"
```

#### Search Logs

```bash
curl "http://localhost:9185/api/logs/admin-service/search?keyword=error"
```

#### Get Log Statistics

```bash
curl "http://localhost:9185/api/logs/admin-service/stats"
```

#### List Archived Logs

```bash
curl "http://localhost:9185/api/logs/admin-service/archived"
```

#### Archive Current Logs

```bash
curl -X POST http://localhost:9185/api/logs/admin-service/archive
```

#### Cleanup Old Logs

```bash
curl -X POST http://localhost:9185/api/logs/admin-service/cleanup
```

#### Health Check

```bash
curl "http://localhost:9185/api/logs/health"
```

### Via Service Injection

```java
import org.springframework.stereotype.Service;
import com.connectflow.logging.service.LogService;
import com.connectflow.logging.dto.LogRequest;

@Service
public class UserService {
    private final LogService logService;
    
    public UserService(LogService logService) {
        this.logService = logService;
    }
    
    public void createUser(User user) {
        // Your business logic
        
        // Log the action
        LogRequest logRequest = new LogRequest();
        logRequest.setLevel("INFO");
        logRequest.setMessage("User created successfully");
        logRequest.setDetails("User ID: " + user.getId() + ", Email: " + user.getEmail());
        
        logService.writeLog("admin-service", logRequest);
    }
    
    public void handleError(Exception e) {
        LogRequest logRequest = new LogRequest();
        logRequest.setLevel("ERROR");
        logRequest.setMessage("An error occurred");
        logRequest.setDetails("Error: " + e.getMessage());
        
        logService.writeLog("admin-service", logRequest);
    }
}
```

## Directory Structure

After running the service, logs will be organized as follows:

```
bnk/
├── admin-service/
│   ├── 2026-05-21.log
│   ├── 2026-05-20.log
│   └── application.log
├── service-broker/
│   ├── 2026-05-21.log
│   └── application.log
└── archive/
    ├── admin-service/
    │   ├── 2026-05-20-admin-service.zip
    │   └── 2026-05-19-admin-service.zip
    └── service-broker/
        └── 2026-05-20-service-broker.zip
```

## Supported Microservices

The logging module supports all microservices in the Connect Flow architecture:

| Service | Port | Module Name |
|---------|------|-------------|
| Service Broker | 1328 | service-broker |
| Admin Service | 9185 | admin-service |
| QR Service | 12221 | qr-service |
| Notification Service | 9020 | ntf-service |
| API Gateway | 7081 | api-gateway |
| App Registry (Eureka) | 8761 | app-registry-eureka |
| iWallet Backoffice | 8982 | iwallet-backoffice |
| Auth Server | 6763 | auth-server |
| UGA Service | 6673 | uga-service |
| iSwitches Admin | 8180 | iswitches-admin |
| API Wallet | 8780 | api-wallet |

## Scheduled Tasks

### Daily Log Archival
- **Schedule**: Every day at 2:00 AM
- **Action**: Automatically archives all logs from the previous day
- **Archive Location**: `bnk/archive/{moduleName}/`

### Weekly Log Cleanup
- **Schedule**: Every Sunday at 3:00 AM
- **Action**: Deletes archived logs older than retention period (default: 30 days)
- **Configuration**: Adjust `app.logging.retention-days` in application.properties

## Configuration Options

| Property | Default | Description |
|----------|---------|-------------|
| `app.logging.base-path` | `bnk` | Base directory for current logs |
| `app.logging.archive-path` | `bnk/archive` | Base directory for archived logs |
| `app.logging.max-file-size` | 10485760 (10MB) | Maximum size of a log file before rotation |
| `app.logging.retention-days` | 30 | Number of days to retain archived logs |
| `app.logging.compression-enabled` | true | Enable ZIP compression for archives |
| `app.logging.module-name` | (empty) | Current service module name |

## Log Levels

Supported log levels:
- **INFO** - General informational messages
- **WARN** - Warning messages for potentially harmful situations
- **ERROR** - Error messages for error events
- **DEBUG** - Detailed debug information

## Best Practices

1. **Consistent Module Names**: Always use the same service name when logging
   ```java
   logService.writeLog("admin-service", logRequest); // Not "admin" or "AdminService"
   ```

2. **Meaningful Messages**: Include relevant context in log messages
   ```java
   logRequest.setMessage("User login attempt"); // Good
   logRequest.setDetails("User ID: " + userId + ", IP: " + ipAddress);
   ```

3. **Error Handling**: Always log errors with full context
   ```java
   try {
       // Code
   } catch (Exception e) {
       LogRequest logRequest = new LogRequest();
       logRequest.setLevel("ERROR");
       logRequest.setMessage("Operation failed");
       logRequest.setDetails(e.getStackTrace()[0].toString());
       logService.writeLog("admin-service", logRequest);
   }
   ```

4. **Storage Management**: Monitor log sizes and adjust configuration
   ```properties
   app.logging.max-file-size=5242880  # 5MB for faster rotation
   app.logging.retention-days=7       # Shorter retention for production
   ```

## Troubleshooting

### Issue: Log files not created
**Solution**: Ensure the application has write permissions to the working directory
```bash
chmod 755 bnk/
```

### Issue: Archive directory not found
**Solution**: Manually create the directory or restart the application
```bash
mkdir -p bnk/archive
```

### Issue: Old logs not being cleaned up
**Solution**: Verify that `@EnableScheduling` is added to your main application class and that the server time is correct

### Issue: File permission denied
**Solution**: Check file permissions on the bnk directory
```bash
ls -la bnk/
```

## API Response Examples

### Write Log Response
```json
{
  "message": "Log entry written successfully"
}
```

### Read Logs Response
```json
{
  "moduleName": "admin-service",
  "timestamp": "2026-05-21T10:30:45.123456",
  "content": "[2026-05-21T10:30:00] [INFO] User login attempt - User ID: usr_123, Status: Success\n[2026-05-21T10:31:00] [INFO] User profile updated...",
  "lineCount": 50
}
```

### Stats Response
```json
{
  "moduleName": "admin-service",
  "currentLogSizeBytes": 2048576,
  "totalArchivedSizeBytes": 10485760,
  "currentLogFiles": 3,
  "archivedLogFiles": 10,
  "currentFiles": ["2026-05-21.log", "2026-05-20.log", "2026-05-19.log"],
  "archivedFiles": ["2026-05-18-admin-service.zip", "2026-05-17-admin-service.zip"]
}
```

## Support & Documentation

For additional help or issues:
1. Check the main README.md
2. Review source code documentation
3. Check application logs in `bnk/{moduleName}/`

---

**Version**: 1.0.0  
**Last Updated**: May 2026
