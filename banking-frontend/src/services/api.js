import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

// Create axios instance with default config
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to include JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      // Token expired or invalid
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  register: (username, password) =>
    api.post('/auth/register', { username, password }),
  
  login: (username, password) =>
    api.post('/auth/login', { username, password }),
};

// Bank API
export const bankAPI = {
  createAccount: (accountNumber, accountHolderName, balance, accountType) =>
    api.post('/bank/accounts', {
      accountNumber,
      accountHolderName,
      balance,
      accountType,
    }),

  getAccount: (accountNumber) =>
    api.get(`/bank/accounts/${accountNumber}`),

  getAllAccounts: () =>
    api.get('/bank/accounts'),

  transfer: (fromAccount, toAccount, amount) =>
    api.post('/bank/transfer', {
      fromAccountNumber: fromAccount,
      toAccountNumber: toAccount,
      amount,
    }),

  getTransactions: (accountNumber) =>
    api.get(`/bank/accounts/${accountNumber}/transactions`),
};

export default api;
