# Logging Implementation Guide

This document explains how logging has been implemented in the banking application using SLF4J and Logback.

## Overview

The application uses **SLF4J** (Simple Logging Facade for Java) as the logging API and **Logback** as the logging implementation. This is the default logging setup in Spring Boot applications.

## Logging Framework

### Dependencies
The logging dependencies are already included via Spring Boot starters:
- `spring-boot-starter` includes `spring-boot-starter-logging`
- `spring-boot-starter-logging` includes:
  - `logback-classic` (Logback implementation)
  - `slf4j-api` (SLF4J API)
  - `log4j-to-slf4j` (bridges Log4j2 to SLF4J)
  - `jul-to-slf4j` (bridges Java Util Logging to SLF4J)

### Lombok Integration
We use Lombok's `@Slf4j` annotation to automatically generate a logger instance in each class:
```java
@Slf4j
public class MyService {
    // Lombok generates: private static final Logger log = LoggerFactory.getLogger(MyService.class);
}
```

## Logging Levels

The application uses different log levels for different scenarios:

### 1. **ERROR** - Critical errors that need immediate attention
- Used for: Authentication failures, validation errors, business rule violations
- Example: Invalid transfer amounts, duplicate account numbers

### 2. **WARN** - Warning conditions that should be reviewed
- Used for: Insufficient balance, business constraint violations
- Example: Transfer attempts with insufficient funds

### 3. **INFO** - Important business events
- Used for: Successful operations, major state changes
- Examples:
  - User registration/login
  - Account creation
  - Successful money transfers
  - Transaction completion

### 4. **DEBUG** - Detailed diagnostic information
- Used for: Internal state, intermediate steps, data retrieval
- Examples:
  - Account lookups
  - Lock acquisitions
  - Balance updates
  - Query results

## Implementation Details

### 1. BankController
```java
@Slf4j
@RestController
@RequestMapping("/api/bank")
public class BankController {
    // Logs incoming requests and responses
    // Example: log.info("Transfer request received: from={}, to={}, amount={}", ...)
}
```

**Logged Events:**
- Account creation requests
- Account retrieval requests
- Transfer requests
- Transaction history queries

### 2. BankService
```java
@Slf4j
@Service
@RequiredArgsConstructor
public class BankService {
    // Logs business logic execution
}
```

**Logged Events:**
- Transfer initiation with parameters
- Validation failures (invalid amounts, duplicate accounts)
- Account locking for transactions
- Insufficient balance warnings
- Balance updates
- Transaction completion
- Account creation success/failure
- Data retrieval operations

### 3. AuthController
```java
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // Logs authentication events
}
```

**Logged Events:**
- Registration attempts
- Registration failures (duplicate username)
- Successful registrations
- Login attempts
- Login success/failure
- JWT token generation

## Log Message Patterns

### Structured Logging
We use parameterized logging for better performance and readability:
```java
// Good - Parameters are only evaluated if the log level is enabled
log.info("Transfer completed: transactionId={}, from={}, to={}, amount={}", 
         id, fromAccount, toAccount, amount);

// Avoid - String concatenation happens regardless of log level
log.info("Transfer completed: transactionId=" + id + ", from=" + fromAccount);
```

### Contextual Information
Log messages include relevant context:
- **Account numbers** for banking operations
- **Usernames** for authentication
- **Transaction IDs** for transfers
- **Amounts** for financial operations
- **Error messages** for failures

## Configuration

### Application Properties
Configure logging in `src/main/resources/application.properties`:

```properties
# Root logging level
logging.level.root=INFO

# Package-specific levels
logging.level.com.example.demo=DEBUG
logging.level.org.springframework.security=INFO
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Log file configuration
logging.file.name=logs/banking-app.log
logging.file.max-size=10MB
logging.file.max-history=30

# Log pattern
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

### Logback Configuration (Optional)
For advanced configuration, create `src/main/resources/logback-spring.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <include resource="org/springframework/boot/logging/logback/defaults.xml"/>
    
    <!-- Console Appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/banking-app.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/banking-app-%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <timeBasedFileNamingAndTriggeringPolicy 
                class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                <maxFileSize>10MB</maxFileSize>
            </timeBasedFileNamingAndTriggeringPolicy>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- Application loggers -->
    <logger name="com.example.demo" level="DEBUG"/>
    <logger name="org.springframework.security" level="INFO"/>
    
    <!-- Root logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

## Viewing Logs

### Console Logs
When running the application, logs appear in the console output:
```
2025-12-14 22:30:15 - Transfer request received: from=ACC001, to=ACC002, amount=1000.00
2025-12-14 22:30:15 - Starting transfer: from=ACC001, to=ACC002, amount=1000.00
2025-12-14 22:30:15 - Accounts locked for transfer: from=ACC001, to=ACC002
2025-12-14 22:30:15 - Account balances updated successfully
2025-12-14 22:30:15 - Transfer completed successfully: transactionId=1, from=ACC001, to=ACC002, amount=1000.00
```

### File Logs
If file logging is configured, logs are written to `logs/banking-app.log`

### Spring Boot Actuator (Optional)
Add actuator for runtime log level management:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Then view/change log levels via:
- GET `/actuator/loggers`
- POST `/actuator/loggers/com.example.demo` with `{"configuredLevel": "DEBUG"}`

## Best Practices

### 1. Use Appropriate Log Levels
- Don't log everything at INFO level
- Use DEBUG for detailed debugging information
- Use WARN for concerning but recoverable situations
- Use ERROR for actual errors

### 2. Log Meaningful Information
- Include relevant identifiers (account numbers, transaction IDs)
- Include operation parameters
- Include outcomes (success/failure)

### 3. Avoid Logging Sensitive Data
- Never log passwords
- Be careful with personal information
- Consider masking account numbers in production

### 4. Use Parameterized Logging
- Always use placeholders: `log.info("User {}", username)`
- Never concatenate: `log.info("User " + username)`

### 5. Log at the Right Location
- Controllers: Log request/response
- Services: Log business logic execution
- Repositories: Usually not needed (use Hibernate SQL logging)

## Example Log Flow for a Transfer

```
INFO  - Transfer request received: from=ACC001, to=ACC002, amount=1000.00
INFO  - Starting transfer: from=ACC001, to=ACC002, amount=1000.00
DEBUG - Accounts locked for transfer: from=ACC001, to=ACC002
DEBUG - Account balances updated successfully
INFO  - Transfer completed successfully: transactionId=123, from=ACC001, to=ACC002, amount=1000.00
```

## Troubleshooting

### Problem: No logs appearing
**Solution:** Check logging level in application.properties

### Problem: Too many logs
**Solution:** Increase log level to WARN or ERROR for noisy packages

### Problem: Logs not written to file
**Solution:** Ensure `logging.file.name` is set and directory has write permissions

## Summary

The logging implementation provides:
- **Comprehensive coverage** across all layers (Controller, Service)
- **Structured logging** with meaningful context
- **Appropriate log levels** for different scenarios
- **Easy configuration** through application properties
- **Production-ready** setup with file rotation support

This logging setup helps with:
- **Debugging** during development
- **Monitoring** in production
- **Auditing** for security and compliance
- **Performance analysis** for optimization
