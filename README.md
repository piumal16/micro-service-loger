# Micro Service Logger

A centralized logging module for Connect Flow microservices architecture built with Spring Boot.

## Features

✅ **Centralized Log Management** - Store logs from all microservices in organized directories
✅ **Log Backup & Archiving** - Automatic compression and archiving of logs
✅ **Log Viewing** - REST API endpoints to retrieve and search logs
✅ **Scheduled Tasks** - Automatic archival (daily 2 AM) and cleanup (weekly Sunday 3 AM)
✅ **Thread-Safe** - Handles concurrent log writes safely
✅ **Modular Design** - Works with all 11 microservices in Connect Flow architecture

## Directory Structure

```
bnk/
├── service-broker/
├── admin-service/
├── qr-service/
├── ntf-service/
├── api-gateway/
├── app-registry-eureka/
├── iwallet-backoffice/
├── auth-server/
├── uga-service/
├── iswitches-admin/
├── api-wallet/
└── archive/
    ├── service-broker/
    ├── admin-service/
    └── ... (other modules)
```

## Installation

1. Clone this repository:
   ```bash
   git clone https://github.com/piumal16/micro-service-loger.git
   ```

2. Copy the logging module into your Spring Boot project:
   ```
   src/main/java/com/connectflow/logging/
   ```

3. Add dependencies to `pom.xml` (see `pom.xml` in this repository)

4. Update your `application.properties` with logging configuration

5. Add `@EnableScheduling` to your main application class

## Quick Start

### Write a Log

```bash
curl -X POST http://localhost:8080/api/logs/admin-service \
  -H "Content-Type: application/json" \
  -d '{
    "level": "INFO",
    "message": "User login attempt",
    "details": "User ID: usr_123"
  }'
```

### Read Logs

```bash
curl "http://localhost:8080/api/logs/admin-service?limit=50"
```

### Search Logs

```bash
curl "http://localhost:8080/api/logs/admin-service/search?keyword=error"
```

### Get Statistics

```bash
curl "http://localhost:8080/api/logs/admin-service/stats"
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/logs/{moduleName}` | Write a log entry |
| GET | `/api/logs/{moduleName}` | Read current logs |
| GET | `/api/logs/{moduleName}/archived` | List archived logs |
| GET | `/api/logs/{moduleName}/search` | Search logs by keyword |
| GET | `/api/logs/{moduleName}/stats` | Get log statistics |
| POST | `/api/logs/{moduleName}/archive` | Archive current logs |
| POST | `/api/logs/{moduleName}/cleanup` | Cleanup old logs |
| GET | `/api/logs/health` | Service health check |

## Configuration

Add to your `application.properties`:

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
```

## Project Structure

```
src/main/java/com/connectflow/logging/
├── config/
│   └── LoggingConfiguration.java
├── service/
│   ├── LogService.java
│   ├── LogArchiveService.java
│   └── LogCleanupService.java
├── controller/
│   └── LogController.java
├── dto/
│   ├── LogRequest.java
│   ├── LogResponse.java
│   └── LogStatsResponse.java
├── util/
│   ├── LogFileManager.java
│   └── LogPathResolver.java
└── exception/
    └── LoggingException.java
```

## Usage Examples

### Programmatic Usage

```java
@Service
public class UserService {
    private final LogService logService;
    
    public UserService(LogService logService) {
        this.logService = logService;
    }
    
    public void createUser(User user) {
        LogRequest logRequest = new LogRequest();
        logRequest.setLevel("INFO");
        logRequest.setMessage("User created");
        logRequest.setDetails("User ID: " + user.getId());
        
        logService.writeLog("admin-service", logRequest);
    }
}
```

## Scheduled Tasks

- **Daily Archival**: Runs at 2:00 AM - Archives all logs older than current date
- **Weekly Cleanup**: Runs Sunday at 3:00 AM - Removes archived logs older than retention period

## Microservices Support

This logging module supports all microservices in the Connect Flow architecture:

- service-broker (port:1328)
- admin-service (port:9185)
- qr-service (port:12221)
- ntf-service (port:9020)
- api-gateway (port:7081)
- app-registry-eureka (port:8761)
- iwallet-backoffice (port:8982)
- auth-server (port:6763)
- uga-service (port:6673)
- iswitches-admin (port:8180)
- api-wallet (port:8780)

## Best Practices

1. **Consistent Module Names**: Use the same service names across all logging calls
2. **Appropriate Log Levels**: Use INFO, DEBUG, WARN, and ERROR appropriately
3. **Contextual Information**: Always include relevant details
4. **Regular Monitoring**: Check log statistics periodically
5. **Storage Management**: Adjust retention policies based on requirements

## Documentation

For detailed implementation guide, see `IMPLEMENTATION_GUIDE.md` in this repository.

## License

MIT

## Support

For issues or questions, please open an issue in this repository.
