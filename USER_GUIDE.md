# Bank Account Transfer System - User Guide

## Table of Contents
1. [Overview](#overview)
2. [Quick Start](#quick-start)
3. [System Requirements](#system-requirements)
4. [Installation & Setup](#installation--setup)
5. [API Reference](#api-reference)
6. [Common Use Cases](#common-use-cases)
7. [Testing Guide](#testing-guide)
8. [Database Configuration](#database-configuration)
9. [Troubleshooting](#troubleshooting)
10. [Architecture Overview](#architecture-overview)
11. [Security Considerations](#security-considerations)
12. [FAQ](#faq)

---

## Overview

The Bank Account Transfer System is a RESTful API application built with Spring Boot that enables secure money transfers between bank accounts. It provides a complete banking backend solution with features like account management, transaction processing, and comprehensive audit trails.

### Key Features
- ✅ **Account Management**: Create and manage bank accounts
- ✅ **Money Transfers**: Secure transfers between accounts
- ✅ **Transaction History**: Complete audit trail of all transactions
- ✅ **Concurrent Safety**: Handles multiple simultaneous transfers safely
- ✅ **Error Handling**: Comprehensive validation and error messages
- ✅ **Database Support**: Works with both H2 (testing) and PostgreSQL (production)

### Technology Stack
- **Framework**: Spring Boot 3.2.2
- **Language**: Java 17+
- **Database**: H2 (in-memory) or PostgreSQL
- **ORM**: Spring Data JPA with Hibernate
- **Build Tool**: Maven
- **API Style**: RESTful JSON APIs

---

## Quick Start

### 1. Start the Application
```bash
mvn spring-boot:run
```

### 2. Test the API (Windows)
Run the provided test script:
```bash
test-api.bat
```

Or use the quick test commands below:

```bash
# Create an account
curl -X POST http://localhost:8080/api/bank/accounts -H "Content-Type: application/json" -d "{\"accountNumber\":\"ACC001\",\"accountHolderName\":\"John Doe\",\"balance\":5000.00}"

# Check the account
curl http://localhost:8080/api/bank/accounts/ACC001
```

### 3. Access H2 Console (Development)
Navigate to: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:bankdb`
- Username: `sa`
- Password: (leave empty)

---

## System Requirements

### Minimum Requirements
- **Java**: JDK 17 or higher
- **Maven**: 3.6+ (included via mvnw wrapper)
- **RAM**: 512 MB minimum
- **Disk**: 100 MB for application

### Optional
- **PostgreSQL**: 12+ (for production use)
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code
- **API Testing Tool**: Postman, Insomnia, or curl

### Supported Operating Systems
- Windows 10/11
- macOS 10.14+
- Linux (Ubuntu, CentOS, etc.)

---

## Installation & Setup

### Step 1: Clone or Download
```bash
cd c:/HPI/demo
```

### Step 2: Verify Java Installation
```bash
java -version
```
Expected output: `java version "17.x.x"` or higher

### Step 3: Build the Project
```bash
mvn clean install
```

### Step 4: Run the Application
```bash
mvn spring-boot:run
```

### Step 5: Verify Application Started
Look for this message in the console:
```
Started DemoApplication in X.XXX seconds
```

The application runs on: **http://localhost:8080**

---

## API Reference

### Base URL
```
http://localhost:8080/api/bank
```

### 1. Create Account

**Endpoint**: `POST /api/bank/accounts`

**Description**: Creates a new bank account with initial balance

**Request Body**:
```json
{
  "accountNumber": "ACC001",
  "accountHolderName": "John Doe",
  "balance": 5000.00
}
```

**Response** (201 Created):
```json
{
  "id": 1,
  "accountNumber": "ACC001",
  "accountHolderName": "John Doe",
  "balance": 5000.00
}
```

**Validation Rules**:
- `accountNumber`: Required, must be unique
- `accountHolderName`: Required, cannot be empty
- `balance`: Required, must be >= 0

**cURL Example**:
```bash
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"ACC001\",\"accountHolderName\":\"John Doe\",\"balance\":5000.00}"
```

---

### 2. Get All Accounts

**Endpoint**: `GET /api/bank/accounts`

**Description**: Retrieves all accounts in the system

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "accountNumber": "ACC001",
    "accountHolderName": "John Doe",
    "balance": 5000.00
  },
  {
    "id": 2,
    "accountNumber": "ACC002",
    "accountHolderName": "Jane Smith",
    "balance": 3000.00
  }
]
```

**cURL Example**:
```bash
curl http://localhost:8080/api/bank/accounts
```

---

### 3. Get Account by Number

**Endpoint**: `GET /api/bank/accounts/{accountNumber}`

**Description**: Retrieves details of a specific account

**Path Parameters**:
- `accountNumber`: The account number to retrieve

**Response** (200 OK):
```json
{
  "id": 1,
  "accountNumber": "ACC001",
  "accountHolderName": "John Doe",
  "balance": 5000.00
}
```

**Error Response** (404 Not Found):
```json
{
  "timestamp": "2025-12-10T12:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found with number: ACC999"
}
```

**cURL Example**:
```bash
curl http://localhost:8080/api/bank/accounts/ACC001
```

---

### 4. Transfer Money

**Endpoint**: `POST /api/bank/transfer`

**Description**: Transfers money from one account to another

**Request Body**:
```json
{
  "fromAccountNumber": "ACC001",
  "toAccountNumber": "ACC002",
  "amount": 1000.00,
  "description": "Payment for services"
}
```

**Response** (200 OK):
```json
{
  "transactionId": 1,
  "fromAccountNumber": "ACC001",
  "toAccountNumber": "ACC002",
  "amount": 1000.00,
  "transactionDate": "2025-12-10T12:30:00",
  "status": "SUCCESS",
  "message": "Transfer completed successfully"
}
```

**Validation Rules**:
- `amount`: Must be greater than 0
- `fromAccountNumber`: Must exist and have sufficient balance
- `toAccountNumber`: Must exist and be different from source account

**Error Responses**:

*Insufficient Balance (400 Bad Request)*:
```json
{
  "timestamp": "2025-12-10T12:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Insufficient balance in account ACC001"
}
```

*Account Not Found (404 Not Found)*:
```json
{
  "timestamp": "2025-12-10T12:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found with number: ACC999"
}
```

**cURL Example**:
```bash
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"ACC001\",\"toAccountNumber\":\"ACC002\",\"amount\":1000.00,\"description\":\"Payment\"}"
```

---

### 5. Get Transaction History

**Endpoint**: `GET /api/bank/accounts/{accountNumber}/transactions`

**Description**: Retrieves all transactions for a specific account (both sent and received)

**Path Parameters**:
- `accountNumber`: The account number to get transactions for

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "fromAccountNumber": "ACC001",
    "toAccountNumber": "ACC002",
    "amount": 1000.00,
    "transactionDate": "2025-12-10T12:30:00",
    "status": "SUCCESS",
    "description": "Payment for services"
  },
  {
    "id": 2,
    "fromAccountNumber": "ACC003",
    "toAccountNumber": "ACC001",
    "amount": 500.00,
    "transactionDate": "2025-12-10T13:15:00",
    "status": "SUCCESS",
    "description": "Refund"
  }
]
```

**cURL Example**:
```bash
curl http://localhost:8080/api/bank/accounts/ACC001/transactions
```

---

## Common Use Cases

### Use Case 1: Setting Up New Accounts

**Scenario**: Setting up a new banking system with multiple accounts

```bash
# Create Account 1 - Business Account
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"BUS001\",\"accountHolderName\":\"ABC Corporation\",\"balance\":100000.00}"

# Create Account 2 - Personal Account
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"PER001\",\"accountHolderName\":\"John Doe\",\"balance\":5000.00}"

# Create Account 3 - Savings Account
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"SAV001\",\"accountHolderName\":\"Jane Smith\",\"balance\":10000.00}"

# Verify all accounts created
curl http://localhost:8080/api/bank/accounts
```

---

### Use Case 2: Processing Monthly Payments

**Scenario**: Processing salary payments from business to employees

```bash
# Pay salary to Employee 1
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"BUS001\",\"toAccountNumber\":\"PER001\",\"amount\":5000.00,\"description\":\"December Salary\"}"

# Pay salary to Employee 2
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"BUS001\",\"toAccountNumber\":\"SAV001\",\"amount\":6000.00,\"description\":\"December Salary\"}"

# Check business account balance
curl http://localhost:8080/api/bank/accounts/BUS001
```

---

### Use Case 3: Personal Money Management

**Scenario**: Moving money between personal and savings accounts

```bash
# Transfer to savings
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"PER001\",\"toAccountNumber\":\"SAV001\",\"amount\":2000.00,\"description\":\"Monthly savings\"}"

# Check transaction history
curl http://localhost:8080/api/bank/accounts/PER001/transactions

# Check updated balances
curl http://localhost:8080/api/bank/accounts/PER001
curl http://localhost:8080/api/bank/accounts/SAV001
```

---

### Use Case 4: Audit and Reconciliation

**Scenario**: Auditing all transactions for a business account

```bash
# Get all transactions for business account
curl http://localhost:8080/api/bank/accounts/BUS001/transactions

# Get current balance
curl http://localhost:8080/api/bank/accounts/BUS001

# Get all accounts overview
curl http://localhost:8080/api/bank/accounts
```

---

## Testing Guide

### Automated Testing

Run the provided batch script (Windows):
```bash
test-api.bat
```

This script will:
1. Create two test accounts
2. Perform a transfer
3. Verify balances
4. Check transaction history

### Manual Testing Steps

#### Test 1: Account Creation
```bash
# Create account
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"TEST001\",\"accountHolderName\":\"Test User\",\"balance\":10000.00}"

# Expected: 201 Created with account details
```

#### Test 2: Duplicate Account Prevention
```bash
# Try creating account with same number
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"TEST001\",\"accountHolderName\":\"Another User\",\"balance\":5000.00}"

# Expected: 400 Bad Request (duplicate account)
```

#### Test 3: Successful Transfer
```bash
# Create second account
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"TEST002\",\"accountHolderName\":\"Test User 2\",\"balance\":5000.00}"

# Transfer money
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"TEST001\",\"toAccountNumber\":\"TEST002\",\"amount\":1000.00,\"description\":\"Test transfer\"}"

# Expected: 200 OK with transaction details
```

#### Test 4: Insufficient Balance
```bash
# Try transferring more than available
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"TEST002\",\"toAccountNumber\":\"TEST001\",\"amount\":50000.00,\"description\":\"Large transfer\"}"

# Expected: 400 Bad Request (insufficient balance)
```

#### Test 5: Invalid Account
```bash
# Transfer to non-existent account
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"TEST001\",\"toAccountNumber\":\"INVALID\",\"amount\":100.00,\"description\":\"Invalid transfer\"}"

# Expected: 404 Not Found
```

#### Test 6: Transaction History
```bash
# Get transaction history
curl http://localhost:8080/api/bank/accounts/TEST001/transactions

# Expected: List of all transactions involving TEST001
```

### Using Postman

1. **Import Collection**: Create a new collection in Postman
2. **Set Base URL**: Use `http://localhost:8080/api/bank` as base
3. **Create Requests**:
   - POST Create Account
   - GET All Accounts
   - GET Account by Number
   - POST Transfer Money
   - GET Transaction History

---

## Database Configuration

### H2 In-Memory Database (Default)

The application uses H2 by default for development and testing.

**Configuration** (in `application.properties`):
```properties
spring.datasource.url=jdbc:h2:mem:bankdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
```

**Features**:
- ✅ No installation required
- ✅ Fast startup
- ✅ Perfect for testing
- ⚠️ Data lost on restart

**Access Console**:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:bankdb`
- Username: `sa`
- Password: (empty)

---

### PostgreSQL (Production)

For production use, switch to PostgreSQL for data persistence.

**Prerequisites**:
1. Install PostgreSQL 12+
2. Create database (or use default `postgres`)

**Configuration** (in `application.properties`):
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.h2.console.enabled=false
spring.jpa.hibernate.ddl-auto=update
```

**See Also**: `POSTGRESQL_SETUP.md` for detailed PostgreSQL setup guide

---

## Troubleshooting

### Common Issues and Solutions

#### 1. Application Won't Start

**Error**: `Port 8080 already in use`

**Solution**:
```bash
# Windows - Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8081
```

---

#### 2. Maven Build Fails

**Error**: `Could not resolve dependencies`

**Solution**:
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```

---

#### 3. Database Connection Failed

**Error**: `Connection refused` or `Authentication failed`

**Solutions**:
- Verify PostgreSQL is running: `sc query postgresql-x64-16`
- Check credentials in `application.properties`
- Verify database exists
- For H2, ensure no other instance is using the database

---

#### 4. Transfer Fails with "Insufficient Balance"

**Issue**: Balance appears sufficient but transfer fails

**Check**:
```bash
# Get current balance
curl http://localhost:8080/api/bank/accounts/ACC001

# Check pending transactions
curl http://localhost:8080/api/bank/accounts/ACC001/transactions
```

**Possible Causes**:
- Concurrent transfers already reduced balance
- Balance check not accounting for pending transactions

---

#### 5. H2 Console Access Denied

**Error**: Cannot access h2-console

**Solutions**:
- Verify `spring.h2.console.enabled=true` in properties
- Access with correct URL: `http://localhost:8080/h2-console`
- Check JDBC URL matches: `jdbc:h2:mem:bankdb`

---

#### 6. API Returns 404

**Error**: All endpoints return 404

**Solutions**:
- Verify base path: `/api/bank`
- Check application started successfully
- Ensure controller is in correct package
- Verify port number (default: 8080)

---

## Architecture Overview

### System Architecture

```
┌─────────────────┐
│   REST Client   │ (Postman, curl, Frontend)
└────────┬────────┘
         │ HTTP/JSON
         ▼
┌─────────────────┐
│ BankController  │ (REST API Layer)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  BankService    │ (Business Logic Layer)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Repositories   │ (Data Access Layer)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│    Database     │ (H2 or PostgreSQL)
└─────────────────┘
```

### Project Structure

```
demo/
├── src/main/java/com/example/demo/
│   ├── controller/
│   │   └── BankController.java          # REST endpoints
│   ├── service/
│   │   └── BankService.java             # Business logic
│   ├── repository/
│   │   ├── AccountRepository.java       # Account data access
│   │   └── TransactionRepository.java   # Transaction data access
│   ├── entity/
│   │   ├── Account.java                 # Account model
│   │   └── Transaction.java             # Transaction model
│   ├── dto/
│   │   ├── AccountDTO.java              # Account response
│   │   ├── TransferRequest.java         # Transfer input
│   │   └── TransferResponse.java        # Transfer output
│   ├── exception/
│   │   ├── AccountNotFoundException.java
│   │   ├── InsufficientBalanceException.java
│   │   └── GlobalExceptionHandler.java  # Error handling
│   └── DemoApplication.java             # Main class
└── src/main/resources/
    └── application.properties            # Configuration
```

### Key Components

#### 1. Controller Layer
- **Purpose**: Handle HTTP requests/responses
- **Responsibilities**: 
  - Validate input
  - Call service methods
  - Return appropriate HTTP status codes
- **File**: `BankController.java`

#### 2. Service Layer
- **Purpose**: Implement business logic
- **Responsibilities**:
  - Process transfers with @Transactional
  - Validate business rules
  - Coordinate repository operations
- **File**: `BankService.java`

#### 3. Repository Layer
- **Purpose**: Database access
- **Responsibilities**:
  - CRUD operations
  - Custom queries
  - Pessimistic locking for concurrent transfers
- **Files**: `AccountRepository.java`, `TransactionRepository.java`

#### 4. Entity Layer
- **Purpose**: Database models
- **Features**:
  - JPA annotations
  - Optimistic locking (@Version)
  - Relationships
- **Files**: `Account.java`, `Transaction.java`

### Data Flow: Money Transfer

```
1. Client → POST /api/bank/transfer
              ↓
2. BankController.transferMoney()
              ↓
3. BankService.transferAmount()
              ↓
4. @Transactional begins
              ↓
5. Lock both accounts (PESSIMISTIC_WRITE)
              ↓
6. Validate balance
              ↓
7. Deduct from source account
              ↓
8. Add to destination account
              ↓
9. Create transaction record
              ↓
10. Save all changes
              ↓
11. @Transactional commits
              ↓
12. Return TransferResponse to client
```

### Concurrency Handling

The application uses multiple strategies to handle concurrent transfers:

1. **Pessimistic Locking**: Prevents simultaneous modification of same account
2. **Optimistic Locking**: Version field detects conflicts
3. **@Transactional**: Ensures atomicity (all-or-nothing)
4. **Transaction Isolation**: Proper isolation levels

**Example**: Two simultaneous transfers from ACC001
```
Transfer A (1000) ──┐
                    ├─→ Lock acquired by first → Completes
Transfer B (2000) ──┘    Waits for lock → Then processes
```

---

## Security Considerations

### Current Implementation

⚠️ **Note**: This is a demo application. Production deployments require additional security measures.

### Recommended Enhancements for Production

#### 1. Authentication & Authorization
```java
// Add Spring Security
@EnableWebSecurity
public class SecurityConfig {
    // Implement JWT or OAuth2
}
```

#### 2. Input Validation
```java
// Add validation annotations
public class TransferRequest {
    @NotNull
    @Positive
    private BigDecimal amount;
    
    @NotBlank
    private String fromAccountNumber;
}
```

#### 3. Rate Limiting
```java
// Prevent abuse
@RateLimit(limit = 10, window = "1m")
public ResponseEntity<TransferResponse> transferMoney()
```

#### 4. HTTPS
```properties
# Enable SSL
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=password
```

#### 5. Database Security
- Use environment variables for credentials
- Encrypt sensitive data
- Implement audit logging
- Regular backups

#### 6. API Security Best Practices
- ✅ Use HTTPS in production
- ✅ Implement authentication (JWT, OAuth2)
- ✅ Add rate limiting
- ✅ Validate all inputs
- ✅ Log security events
- ✅ Implement CORS policies
- ✅ Use prepared statements (already done via JPA)

---

## FAQ

### General Questions

**Q: Can I use this in production?**
A: This is a demo application. For production, add authentication, authorization, enhanced security, monitoring, and proper error handling.

**Q: How do I change the port?**
A: Add `server.port=8081` to `application.properties`

**Q: Can multiple users transfer simultaneously?**
A: Yes, the application uses pessimistic locking to handle concurrent transfers safely.

**Q: Is data persisted?**
A: With H2 (default): No, data is lost on restart. With PostgreSQL: Yes, data persists.

---

### Technical Questions

**Q: How are concurrent transfers handled?**
A: Using `@Lock(LockModeType.PESSIMISTIC_WRITE)` on account queries, ensuring only one transaction can modify an account at a time.

**Q: What happens if a transfer fails mid-way?**
A: The `@Transactional` annotation ensures atomicity - if any step fails, all changes are rolled back.

**Q: Can I transfer to the same account?**
A: No, the system validates and prevents transfers to the same account.

**Q: What if I transfer more than the balance?**
A: The system throws `InsufficientBalanceException` (400 Bad Request) and the transfer is not processed.

**Q: Are failed transfers recorded?**
A: Yes, all transaction attempts (success and failure) are recorded with their status.

---

### Integration Questions

**Q: How do I integrate with a frontend?**
A: Use the REST APIs with fetch/axios:
```javascript
// Create account
const response = await fetch('http://localhost:8080/api/bank/accounts', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    accountNumber: 'ACC001',
    accountHolderName: 'John Doe',
    balance: 5000.00
  })
});
```

**Q: Does this support microservices architecture?**
A: This is a monolithic application. For microservices, separate services would be needed for accounts, transactions, notifications, etc.

**Q: Can I add more features?**
A: Yes! Consider adding:
- Account types (savings, checking, business)
- Interest calculation
- Transaction fees
- Scheduled transfers
- Multi-currency support
- Email notifications
- Account statements

---

## Additional Resources

### Documentation Files
- `README.md` - Quick start and basic documentation
- `POSTGRESQL_SETUP.md` - PostgreSQL configuration guide
- `test-api.bat` - Automated API testing script

### External Resources
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Guide](https://spring.io/guides/gs/accessing-data-jpa/)
- [RESTful API Best Practices](https://restfulapi.net/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

### Support
For issues or questions:
1. Check this user guide
2. Review error messages in console
3. Check application logs
4. Verify database connection
5. Test with provided `test-api.bat` script

---

## Version History

**Version 1.0** (Current)
- ✅ Account management (CRUD)
- ✅ Money transfers with validation
- ✅ Transaction history
- ✅ Concurrent transfer safety
- ✅ H2 and PostgreSQL support
- ✅ Comprehensive error handling
- ✅ REST API with JSON

---

**Last Updated**: December 10, 2025

**Application Version**: 1.0.0

**Spring Boot Version**: 3.2.2
