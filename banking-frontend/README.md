# Banking System - React Frontend

This is the React frontend application for the Banking System. It provides a user-friendly interface to interact with the banking backend API.

## Features

- User Authentication (Login/Register)
- Account Management
- Money Transfers
- Transaction History
- Responsive Design

## Prerequisites

Before running this application, ensure you have the following installed:

- **Node.js** (version 14.x or higher)
- **npm** (comes with Node.js)
- **Spring Boot Backend** running on `http://localhost:8080`

## Installation

1. Navigate to the frontend directory:
```bash
cd banking-frontend
```

2. Install all required dependencies:
```bash
npm install
```

This will install:
- React 18.2.0
- React Router DOM 6.20.0
- Axios 1.6.2
- React Scripts 5.0.1

## Running the Application

### Step 1: Start the Backend Server

Before starting the frontend, make sure your Spring Boot backend is running on `http://localhost:8080`.

From the root project directory (c:/HPI/demo):
```bash
mvn spring-boot:run
```

Or if using the Maven wrapper:
```bash
./mvnw spring-boot:run
```

### Step 2: Start the React Development Server

In a separate terminal, from the `banking-frontend` directory:
```bash
npm start
```

The application will automatically open in your default browser at:
```
http://localhost:3000
```

If it doesn't open automatically, navigate to `http://localhost:3000` in your browser.

## Application Structure

```
banking-frontend/
├── public/
│   └── index.html          # HTML template
├── src/
│   ├── components/
│   │   ├── Login.js        # Login component
│   │   ├── Register.js     # Registration component
│   │   ├── Dashboard.js    # Main dashboard component
│   │   ├── Auth.css        # Styles for auth components
│   │   └── Dashboard.css   # Styles for dashboard
│   ├── services/
│   │   └── api.js          # API configuration and endpoints
│   ├── App.js              # Main app component with routing
│   └── index.js            # Application entry point
├── package.json            # Dependencies and scripts
└── README.md              # This file
```

## Available Scripts

- `npm start` - Runs the app in development mode
- `npm build` - Builds the app for production
- `npm test` - Runs the test suite
- `npm eject` - Ejects from Create React App (irreversible)

## Using the Application

### 1. Register a New User
- Navigate to the Register page
- Enter a username and password
- Click "Register"

### 2. Login
- Navigate to the Login page
- Enter your credentials
- Click "Login"

### 3. Create an Account
- Once logged in, go to "Create Account" tab
- Fill in account details (account number, name, initial balance, type)
- Click "Create Account"

### 4. Transfer Money
- Go to "Transfer Money" tab
- Enter source account number
- Enter destination account number
- Enter amount
- Click "Transfer"

### 5. View Transactions
- Go to "My Accounts" tab
- Click "View Transactions" on any account card
- See the transaction history

## API Configuration

The frontend is configured to communicate with the backend at:
```javascript
http://localhost:8080/api
```

This can be changed in `src/services/api.js` if needed.

## Troubleshooting

### Port Already in Use
If port 3000 is already in use, you can:
1. Stop the process using port 3000
2. Or the app will prompt you to use a different port

### Backend Connection Issues
- Ensure the Spring Boot backend is running on `http://localhost:8080`
- Check the browser console for any CORS errors
- Verify the API endpoints in `src/services/api.js`

### Dependencies Installation Issues
If `npm install` fails:
```bash
# Clear npm cache
npm cache clean --force

# Delete node_modules and package-lock.json
rm -rf node_modules package-lock.json

# Reinstall dependencies
npm install
```

## Browser Support

This application works best in:
- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Development Notes

- The app uses JWT tokens for authentication stored in localStorage
- Auto-redirects to login if token expires or is invalid
- Includes request/response interceptors for API calls
- Uses React Router v6 for navigation

## Production Build

To create a production build:
```bash
npm run build
```

This creates an optimized production build in the `build` folder.

## License

This project is part of the Banking System demonstration application.
