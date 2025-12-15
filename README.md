# Bank Account Transfer System

A Spring Boot application that implements a bank account transfer system with REST APIs.

## Features

- ✅ Create bank accounts
- ✅ Transfer money between accounts
- ✅ View account details and balance
- ✅ Transaction history tracking
- ✅ Concurrent transaction handling with pessimistic locking
- ✅ Comprehensive error handling
- ✅ H2 in-memory database

## Technologies Used

- Spring Boot 3.2.2
- Spring Data JPA
- H2 Database
- Lombok
- Maven

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Create Account
**POST** `/api/bank/accounts`

**Request Body:**
```json
{
  "accountNumber": "ACC001",
  "accountHolderName": "John Doe",
  "balance": 5000.00
}
```

**Response:**
```json
{
  "id": 1,
  "accountNumber": "ACC001",
  "accountHolderName": "John Doe",
  "balance": 5000.00
}
```

### 2. Get All Accounts
**GET** `/api/bank/accounts`

**Response:**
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

### 3. Get Account by Number
**GET** `/api/bank/accounts/{accountNumber}`

**Example:** `/api/bank/accounts/ACC001`

**Response:**
```json
{
  "id": 1,
  "accountNumber": "ACC001",
  "accountHolderName": "John Doe",
  "balance": 5000.00
}
```

### 4. Transfer Money
**POST** `/api/bank/transfer`

**Request Body:**
```json
{
  "fromAccountNumber": "ACC001",
  "toAccountNumber": "ACC002",
  "amount": 1000.00,
  "description": "Payment for services"
}
```

**Response:**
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

### 5. Get Account Transaction History
**GET** `/api/bank/accounts/{accountNumber}/transactions`

**Example:** `/api/bank/accounts/ACC001/transactions`

**Response:**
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
  }
]
```

## Testing with cURL

### Create two accounts:
```bash
# Account 1
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"ACC001\",\"accountHolderName\":\"John Doe\",\"balance\":5000.00}"

# Account 2
curl -X POST http://localhost:8080/api/bank/accounts \
  -H "Content-Type: application/json" \
  -d "{\"accountNumber\":\"ACC002\",\"accountHolderName\":\"Jane Smith\",\"balance\":3000.00}"
```

### Transfer money:
```bash
curl -X POST http://localhost:8080/api/bank/transfer \
  -H "Content-Type: application/json" \
  -d "{\"fromAccountNumber\":\"ACC001\",\"toAccountNumber\":\"ACC002\",\"amount\":1000.00,\"description\":\"Payment\"}"
```

### Check account balance:
```bash
curl http://localhost:8080/api/bank/accounts/ACC001
```

### View transaction history:
```bash
curl http://localhost:8080/api/bank/accounts/ACC001/transactions
```

## Error Handling

The application handles various error scenarios:

- **Account Not Found (404):** When trying to access or transfer from/to a non-existent account
- **Insufficient Balance (400):** When trying to transfer more than available balance
- **Invalid Amount (400):** When transfer amount is zero or negative
- **Duplicate Account (400):** When trying to create an account with existing account number
- **Same Account Transfer (400):** When trying to transfer to the same account

## H2 Database Console

Access the H2 console at: `http://localhost:8080/h2-console`

**Connection Settings:**
- JDBC URL: `jdbc:h2:mem:bankdb`
- Username: `sa`
- Password: (leave empty)

## Project Structure

```
src/main/java/com/example/demo/
├── controller/
│   └── BankController.java       # REST API endpoints
├── service/
│   └── BankService.java          # Business logic
├── repository/
│   ├── AccountRepository.java    # Account data access
│   └── TransactionRepository.java # Transaction data access
├── entity/
│   ├── Account.java              # Account entity
│   └── Transaction.java          # Transaction entity
├── dto/
│   ├── AccountDTO.java           # Account response DTO
│   ├── TransferRequest.java      # Transfer request DTO
│   └── TransferResponse.java     # Transfer response DTO
├── exception/
│   ├── AccountNotFoundException.java
│   ├── InsufficientBalanceException.java
│   └── GlobalExceptionHandler.java
└── DemoApplication.java          # Main application class
```

## Key Features Implementation

### 1. Transaction Safety
- Uses `@Transactional` annotation to ensure atomicity
- Pessimistic locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) prevents concurrent modification issues
- Optimistic locking with `@Version` field in Account entity

### 2. Data Validation
- Balance validation before transfer
- Prevents negative or zero transfers
- Prevents transfers to the same account
- Records failed transactions for audit trail

### 3. Comprehensive Error Messages
- Custom exceptions for different error scenarios
- Global exception handler for consistent error responses
- Detailed error messages for troubleshooting
