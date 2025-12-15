# API Testing Guide - Banking Application

## Table of Contents
1. [Overview](#overview)
2. [Base Configuration](#base-configuration)
3. [Authentication Endpoints](#authentication-endpoints)
4. [Banking Endpoints](#banking-endpoints)
5. [Complete Testing Workflow](#complete-testing-workflow)
6. [Error Handling](#error-handling)
7. [Postman Collection Setup](#postman-collection-setup)
8. [Quick Reference](#quick-reference)

---

## Overview

This document provides comprehensive testing instructions for all API endpoints in the Banking Application. The application uses JWT (JSON Web Token) authentication for securing endpoints.

**Application Type:** Spring Boot REST API  
**Authentication:** JWT Bearer Token  
**Default Port:** 8080  
**Base URL:** `http://localhost:8080`

---

## Base Configuration

### Server Details
- **Host:** localhost
- **Port:** 8080
- **Protocol:** HTTP
- **Base URL:** `http://localhost:8080`

### Security
- **Authentication Type:** JWT (JSON Web Token)
- **Token Expiration:** 1 hour (3600000 ms)
- **Password Encryption:** BCrypt
- **Session Management:** Stateless

### Headers Required
```
Content-Type: application/json
Authorization: Bearer <JWT_TOKEN>  // For protected endpoints only
```

---

## Authentication Endpoints

### 🔐 1. Register New Account

**Endpoint:** `POST /api/auth/register`  
**Authentication:** None (Public)  
**Description:** Create a new user account with credentials

#### Request
```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "accountHolderName": "john_doe",
  "password": "SecurePass123"
}
```

#### cURL Command
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"accountHolderName\":\"john_doe\",\"password\":\"SecurePass123\"}"
```

#### Response - Success (200 OK)
```http
HTTP/1.1 200 OK
```

#### Response - Error (400 Bad Request)
```http
HTTP/1.1 400 Bad Request

Account already exists
```

---

### 🔑 2. Login (Authenticate)

**Endpoint:** `POST /api/auth/login`  
**Authentication:** None (Public)  
**Description:** Authenticate user and receive JWT token

#### Request
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "accountHolderName": "john_doe",
  "password": "SecurePass123"
}
```

#### cURL Command
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"accountHolderName\":\"john_doe\",\"password\":\"SecurePass123\"}"
```

#### Response - Success (200 OK)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huX2RvZSIsImlhdCI6MTYzMjg1MjQwMCwiZXhwIjoxNjMyODU2MDAwfQ.signature"
}
```

#### Response - Error (401 Unauthorized)
```http
HTTP/1.1 401 Unauthorized
```

**Important:** Save the token from the response. You'll need it for all protected endpoints!

---

## Banking Endpoints

All banking endpoints require JWT authentication. Include the token in the Authorization header:
```
Authorization: Bearer <YOUR_JWT_TOKEN>
```

---

### 💰 3. Transfer Money

**Endpoint:** `POST /api/bank/transfer`  
**Authentication:** Required (JWT Bearer Token)  
**Description:** Transfer money from one account to another

#### Request
```http
POST http://localhost:8080/api/bank/transfer
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

{
  "fromAccountNumber": "ACC001",
  "toAccountNumber": "ACC002",
  "amount": 500.00,
  "description": "Payment for services"
}
```

#### cURL Command (Windows CMD)
```bash
curl -X POST http://localhost:8080/api/bank/transfer ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" ^
  -d "{\"fromAccountNumber\":\"ACC001\",\"toAccountNumber\":\"ACC002\",\"amount\":500.00,\"description\":\"Payment for services\"}"
```

#### Response - Success (200 OK)
```json
{
  "transactionId": "TXN123456",
  "fromAccountNumber": "ACC001",
  "toAccountNumber": "ACC002",
  "amount": 500.00,
  "timestamp": "2025-12-12T13:30:00",
  "status": "SUCCESS",
  "message": "Transfer completed successfully"
}
```

#### Possible Errors
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Account not found
- `409 Conflict` - Insufficient balance
- `401 Unauthorized` - Missing or invalid JWT token

---

### 🏦 4. Create Bank Account

**Endpoint:** `POST /api/bank/accounts`  
**Authentication:** Required (JWT Bearer Token)  
**Description:** Create a new bank account

#### Request
```http
POST http://localhost:8080/api/bank/accounts
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

{
  "accountNumber": "ACC003",
  "accountHolderName": "jane_smith",
  "balance": 1000.00,
  "accountType": "SAVINGS",
  "passwordHash": "$2a$10$encodedPasswordHash",
  "role": "ROLE_USER"
}
```

#### cURL Command (Windows CMD)
```bash
curl -X POST http://localhost:8080/api/bank/accounts ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" ^
  -d "{\"accountNumber\":\"ACC003\",\"accountHolderName\":\"jane_smith\",\"balance\":1000.00,\"accountType\":\"SAVINGS\",\"passwordHash\":\"$2a$10$encodedPasswordHash\",\"role\":\"ROLE_USER\"}"
```

#### Response - Success (201 Created)
```json
{
  "id": 3,
  "accountNumber": "ACC003",
  "accountHolderName": "jane_smith",
  "balance": 1000.00,
  "accountType": "SAVINGS"
}
```

**Note:** Account types include: `SAVINGS`, `CHECKING`, `BUSINESS`

---

### 📊 5. Get Account Details

**Endpoint:** `GET /api/bank/accounts/{accountNumber}`  
**Authentication:** Required (JWT Bearer Token)  
**Description:** Retrieve details of a specific account by account number

#### Request
```http
GET http://localhost:8080/api/bank/accounts/ACC001
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

#### cURL Command (Windows CMD)
```bash
curl -X GET http://localhost:8080/api/bank/accounts/ACC001 ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

#### Response - Success (200 OK)
```json
{
  "id": 1,
  "accountNumber": "ACC001",
  "accountHolderName": "john_doe",
  "balance": 5500.00,
  "accountType": "CHECKING"
}
```

#### Response - Error (404 Not Found)
```json
{
  "timestamp": "2025-12-12T13:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found with number: ACC999"
}
```

---

### 📋 6. Get All Accounts

**Endpoint:** `GET /api/bank/accounts`  
**Authentication:** Required (JWT Bearer Token)  
**Description:** Retrieve a list of all bank accounts

#### Request
```http
GET http://localhost:8080/api/bank/accounts
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

#### cURL Command (Windows CMD)
```bash
curl -X GET http://localhost:8080/api/bank/accounts ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

#### Response - Success (200 OK)
```json
[
  {
    "id": 1,
    "accountNumber": "ACC001",
    "accountHolderName": "john_doe",
    "balance": 5500.00,
    "accountType": "CHECKING"
  },
  {
    "id": 2,
    "accountNumber": "ACC002",
    "accountHolderName": "jane_smith",
    "balance": 3200.00,
    "accountType": "SAVINGS"
  },
  {
    "id": 3,
    "accountNumber": "ACC003",
    "accountHolderName": "bob_johnson",
    "balance": 12000.00,
    "accountType": "BUSINESS"
  }
]
```

---

### 📜 7. Get Account Transaction History

**Endpoint:** `GET /api/bank/accounts/{accountNumber}/transactions`  
**Authentication:** Required (JWT Bearer Token)  
**Description:** Retrieve transaction history for a specific account

#### Request
```http
GET http://localhost:8080/api/bank/accounts/ACC001/transactions
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

#### cURL Command (Windows CMD)
```bash
curl -X GET http://localhost:8080/api/bank/accounts/ACC001/transactions ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

#### Response - Success (200 OK)
```json
[
  {
    "id": 1,
    "transactionType": "TRANSFER_OUT",
    "amount": 500.00,
    "fromAccountNumber": "ACC001",
    "toAccountNumber": "ACC002",
    "timestamp": "2025-12-12T10:30:00",
    "description": "Payment for services",
    "balanceAfter": 5500.00
  },
  {
    "id": 2,
    "transactionType": "TRANSFER_IN",
    "amount": 1000.00,
    "fromAccountNumber": "ACC003",
    "toAccountNumber": "ACC001",
    "timestamp": "2025-12-11T15:20:00",
    "description": "Refund",
    "balanceAfter": 6000.00
  }
]
```

---

## Complete Testing Workflow

### Step-by-Step Testing Guide

#### 1. **Start the Application**
```bash
# Make sure PostgreSQL is running (if using PostgreSQL)
# Navigate to project directory
cd c:/HPI/demo

# Run the application
mvnw spring-boot:run

# Or if already built
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

#### 2. **Register a New User**
```bash
curl -X POST http://localhost:8080/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"accountHolderName\":\"testuser\",\"password\":\"password123\"}"
```

#### 3. **Login to Get JWT Token**
```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"accountHolderName\":\"testuser\",\"password\":\"password123\"}"
```

**Save the token from the response!** Example response:
```json
{"token":"eyJhbGciOiJIUzI1NiJ9..."}
```

#### 4. **Create Bank Accounts**

First account:
```bash
curl -X POST http://localhost:8080/api/bank/accounts ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN" ^
  -d "{\"accountNumber\":\"ACC001\",\"accountHolderName\":\"testuser\",\"balance\":10000.00,\"accountType\":\"CHECKING\",\"passwordHash\":\"$2a$10$dummy\",\"role\":\"ROLE_USER\"}"
```

Second account:
```bash
curl -X POST http://localhost:8080/api/bank/accounts ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN" ^
  -d "{\"accountNumber\":\"ACC002\",\"accountHolderName\":\"testuser\",\"balance\":5000.00,\"accountType\":\"SAVINGS\",\"passwordHash\":\"$2a$10$dummy\",\"role\":\"ROLE_USER\"}"
```

#### 5. **Get All Accounts**
```bash
curl -X GET http://localhost:8080/api/bank/accounts ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 6. **Transfer Money**
```bash
curl -X POST http://localhost:8080/api/bank/transfer ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN" ^
  -d "{\"fromAccountNumber\":\"ACC001\",\"toAccountNumber\":\"ACC002\",\"amount\":1000.00,\"description\":\"Test transfer\"}"
```

#### 7. **Check Account Balance**
```bash
curl -X GET http://localhost:8080/api/bank/accounts/ACC001 ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 8. **View Transaction History**
```bash
curl -X GET http://localhost:8080/api/bank/accounts/ACC001/transactions ^
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Error Handling

### Common HTTP Status Codes

| Status Code | Meaning | Common Causes |
|------------|---------|---------------|
| 200 OK | Success | Request processed successfully |
| 201 Created | Resource created | Account created successfully |
| 400 Bad Request | Invalid input | Missing required fields, invalid data format |
| 401 Unauthorized | Authentication failed | Invalid credentials, missing/expired token |
| 403 Forbidden | Access denied | Valid token but insufficient permissions |
| 404 Not Found | Resource not found | Account or transaction doesn't exist |
| 409 Conflict | Business rule violation | Insufficient balance, duplicate account |
| 500 Internal Server Error | Server error | Database connection issues, unexpected errors |

### Common Error Scenarios

#### 1. Missing JWT Token
```json
{
  "timestamp": "2025-12-12T13:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource"
}
```

#### 2. Expired JWT Token
```json
{
  "timestamp": "2025-12-12T13:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "JWT token has expired"
}
```

#### 3. Insufficient Balance
```json
{
  "timestamp": "2025-12-12T13:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient balance in account ACC001"
}
```

#### 4. Account Not Found
```json
{
  "timestamp": "2025-12-12T13:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found with number: ACC999"
}
```

---

## Postman Collection Setup

### Setting Up Postman for Testing

#### 1. Create Environment Variables
In Postman, create a new environment with these variables:
- `base_url` = `http://localhost:8080`
- `jwt_token` = (leave empty, will be set after login)

#### 2. Collection Structure
```
Banking API Collection
├── Auth
│   ├── Register
│   └── Login
└── Bank Operations
    ├── Create Account
    ├── Get All Accounts
    ├── Get Account Details
    ├── Transfer Money
    └── Get Transactions
```

#### 3. Auto-Save JWT Token
In the Login request, add this to the "Tests" tab:
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

var jsonData = pm.response.json();
pm.environment.set("jwt_token", jsonData.token);
```

#### 4. Use Token in Protected Endpoints
For all protected endpoints, add to Authorization tab:
- Type: Bearer Token
- Token: `{{jwt_token}}`

---

## Quick Reference

### All API Endpoints Summary

| Method | Endpoint | Auth Required | Description |
|--------|----------|---------------|-------------|
| POST | `/api/auth/register` | No | Register new user |
| POST | `/api/auth/login` | No | Login and get JWT token |
| POST | `/api/bank/transfer` | Yes | Transfer money between accounts |
| POST | `/api/bank/accounts` | Yes | Create new bank account |
| GET | `/api/bank/accounts` | Yes | Get all accounts |
| GET | `/api/bank/accounts/{accountNumber}` | Yes | Get specific account details |
| GET | `/api/bank/accounts/{accountNumber}/transactions` | Yes | Get account transaction history |

### Quick Test Commands (Windows CMD)

```bash
# Set your JWT token as environment variable
set JWT_TOKEN=your_token_here

# Then use %JWT_TOKEN% in commands
curl -X GET http://localhost:8080/api/bank/accounts -H "Authorization: Bearer %JWT_TOKEN%"
```

### Authentication Flow

```
1. Register → POST /api/auth/register
2. Login → POST /api/auth/login → Receive JWT Token
3. Use Token → Add "Authorization: Bearer <token>" header to all protected requests
4. Token expires after 1 hour → Login again to get new token
```

---

**End of API Testing Guide**
