# React Frontend Setup and Running Instructions

## Quick Start Guide

This document provides step-by-step instructions to run the React frontend application for the Banking System.

## What Was Set Up

The React application now includes:
- ✅ `package.json` - Project configuration and dependencies
- ✅ `public/index.html` - HTML entry point
- ✅ `src/index.js` - JavaScript entry point
- ✅ `src/App.js` - Main application with routing
- ✅ `src/components/` - Login, Register, Dashboard components
- ✅ `src/services/api.js` - Backend API integration
- ✅ CSS styling files

## Prerequisites

1. **Node.js and npm** installed on your system
   - Check if installed: `node --version` and `npm --version`
   - Download from: https://nodejs.org/ (if not installed)

2. **PostgreSQL database** running (for the backend)

3. **Spring Boot backend** must be running on `http://localhost:8080`

## Step-by-Step Instructions

### Step 1: Install Node.js Dependencies

Open a terminal and navigate to the frontend directory:

```bash
cd banking-frontend
```

Install all required dependencies:

```bash
npm install
```

This will install React, React Router, Axios, and other necessary packages. The installation may take a few minutes.

### Step 2: Start the Spring Boot Backend

In a **separate terminal**, from the root project directory (`c:/HPI/demo`):

```bash
mvnw.cmd spring-boot:run
```

**Important:** Wait until you see a message like "Started DemoApplication" indicating the backend is ready.

The backend will run on: `http://localhost:8080`

### Step 3: Start the React Development Server

Back in your **first terminal** (in the `banking-frontend` directory):

```bash
npm start
```

The React app will:
- Start the development server on `http://localhost:3000`
- Automatically open your default browser
- Show the login page

If the browser doesn't open automatically, manually navigate to: `http://localhost:3000`

## Using the Application

### 1. Register a New User
- Click on "Register" link or navigate to the Register page
- Enter a username and password (both required)
- Click "Register" button
- You'll be automatically redirected to the dashboard

### 2. Login
- Enter your username and password
- Click "Login"
- Upon successful login, you'll see the dashboard

### 3. Create a Bank Account
- Click on the "Create Account" tab
- Fill in:
  - Account Number (e.g., ACC001)
  - Account Holder Name
  - Initial Balance (e.g., 1000.00)
  - Account Type (Savings, Checking, or Business)
- Click "Create Account"

### 4. View Your Accounts
- Click on "My Accounts" tab
- See all your created accounts with balances
- Click "View Transactions" on any account to see its transaction history

### 5. Transfer Money
- Click on "Transfer Money" tab
- Enter:
  - From Account Number (source account)
  - To Account Number (destination account)
  - Amount to transfer
- Click "Transfer"
- Both accounts will be updated

## Common Commands

| Command | Description |
|---------|-------------|
| `npm start` | Start development server |
| `npm run build` | Create production build |
| `npm test` | Run tests |
| `npm install` | Install dependencies |

## Troubleshooting

### Issue: "npm: command not found"
**Solution:** Install Node.js from https://nodejs.org/

### Issue: "Port 3000 is already in use"
**Solution:** 
- Stop any other process using port 3000
- Or when prompted, type 'Y' to run on a different port

### Issue: "Cannot connect to backend"
**Solution:**
- Ensure the Spring Boot backend is running on `http://localhost:8080`
- Check if PostgreSQL database is running
- Verify the backend shows "Started DemoApplication" in the console

### Issue: "Module not found" errors
**Solution:**
```bash
# Delete node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

### Issue: Backend API errors (401, 403, etc.)
**Solution:**
- Clear browser's localStorage: F12 > Application > Local Storage > Clear All
- Re-register or login again

## File Structure

```
banking-frontend/
├── public/
│   └── index.html              # HTML template
├── src/
│   ├── components/
│   │   ├── Login.js            # Login page
│   │   ├── Register.js         # Registration page
│   │   ├── Dashboard.js        # Main dashboard
│   │   ├── Auth.css            # Auth styling
│   │   └── Dashboard.css       # Dashboard styling
│   ├── services/
│   │   └── api.js              # API configuration
│   ├── App.js                  # Main app with routing
│   └── index.js                # Entry point
├── package.json                # Dependencies
└── README.md                   # Detailed documentation
```

## API Endpoints Used

The frontend communicates with these backend endpoints:

- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `GET /api/bank/accounts` - Get all accounts
- `POST /api/bank/accounts` - Create new account
- `GET /api/bank/accounts/{accountNumber}` - Get specific account
- `POST /api/bank/transfer` - Transfer money
- `GET /api/bank/accounts/{accountNumber}/transactions` - Get transactions

## Development Mode Features

When running in development mode (`npm start`):
- Hot reload - Changes are reflected immediately
- Error overlay - Compilation errors shown in browser
- Source maps - Easier debugging
- Console warnings for React best practices

## Production Deployment

To create a production build:

```bash
npm run build
```

This creates an optimized build in the `build/` folder that can be deployed to any static hosting service.

## Browser Compatibility

The application works in:
- ✅ Chrome (recommended)
- ✅ Firefox
- ✅ Safari
- ✅ Edge
- ✅ Opera

## Security Notes

- JWT tokens are stored in browser's localStorage
- Tokens automatically included in API requests via Axios interceptors
- Auto-redirect to login on token expiration
- Password fields use type="password" for security

## Support

For detailed documentation, see:
- `banking-frontend/README.md` - Complete frontend documentation
- `API_TESTING_GUIDE.md` - Backend API documentation
- `USER_GUIDE.md` - Application usage guide

## Summary

**To run the React app:**

1. `cd banking-frontend`
2. `npm install` (first time only)
3. Start backend: `mvnw.cmd spring-boot:run` (in separate terminal)
4. `npm start`
5. Open browser to `http://localhost:3000`

That's it! Your Banking System frontend is now running.
