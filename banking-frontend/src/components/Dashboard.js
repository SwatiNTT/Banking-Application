import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { bankAPI } from '../services/api';
import './Dashboard.css';

function Dashboard({ setIsAuthenticated }) {
  const [activeTab, setActiveTab] = useState('accounts');
  const [accounts, setAccounts] = useState([]);
  const [selectedAccount, setSelectedAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  
  // Form states
  const [newAccount, setNewAccount] = useState({
    accountNumber: '',
    accountHolderName: '',
    balance: '',
    accountType: 'SAVINGS'
  });
  
  const [transferForm, setTransferForm] = useState({
    fromAccount: '',
    toAccount: '',
    amount: ''
  });

  const navigate = useNavigate();
  const username = localStorage.getItem('username');

  useEffect(() => {
    if (activeTab === 'accounts') {
      loadAccounts();
    }
  }, [activeTab]);

  const loadAccounts = async () => {
    try {
      setLoading(true);
      const response = await bankAPI.getAllAccounts();
      setAccounts(response.data);
      setError('');
    } catch (err) {
      setError('Failed to load accounts');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateAccount = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      await bankAPI.createAccount(
        newAccount.accountNumber,
        newAccount.accountHolderName,
        parseFloat(newAccount.balance),
        newAccount.accountType
      );
      setSuccess('Account created successfully!');
      setNewAccount({
        accountNumber: '',
        accountHolderName: '',
        balance: '',
        accountType: 'SAVINGS'
      });
      loadAccounts();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create account');
    } finally {
      setLoading(false);
    }
  };

  const handleTransfer = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      const response = await bankAPI.transfer(
        transferForm.fromAccount,
        transferForm.toAccount,
        parseFloat(transferForm.amount)
      );
      setSuccess(`Transfer successful! Transaction ID: ${response.data.transactionId}`);
      setTransferForm({
        fromAccount: '',
        toAccount: '',
        amount: ''
      });
      loadAccounts();
    } catch (err) {
      setError(err.response?.data?.message || 'Transfer failed');
    } finally {
      setLoading(false);
    }
  };

  const handleViewTransactions = async (accountNumber) => {
    setError('');
    setLoading(true);
    setSelectedAccount(accountNumber);

    try {
      const response = await bankAPI.getTransactions(accountNumber);
      setTransactions(response.data);
      setActiveTab('transactions');
    } catch (err) {
      setError('Failed to load transactions');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    setIsAuthenticated(false);
    navigate('/login');
  };

  return (
    <div className="dashboard">
      <nav className="dashboard-nav">
        <div className="nav-brand">
          <h2>🏦 Banking System</h2>
          <p>Welcome, {username}</p>
        </div>
        <button onClick={handleLogout} className="btn-logout">
          Logout
        </button>
      </nav>

      <div className="dashboard-content">
        <div className="tabs">
          <button
            className={activeTab === 'accounts' ? 'tab active' : 'tab'}
            onClick={() => setActiveTab('accounts')}
          >
            My Accounts
          </button>
          <button
            className={activeTab === 'create' ? 'tab active' : 'tab'}
            onClick={() => setActiveTab('create')}
          >
            Create Account
          </button>
          <button
            className={activeTab === 'transfer' ? 'tab active' : 'tab'}
            onClick={() => setActiveTab('transfer')}
          >
            Transfer Money
          </button>
          {activeTab === 'transactions' && (
            <button
              className="tab active"
              onClick={() => setActiveTab('transactions')}
            >
              Transactions
            </button>
          )}
        </div>

        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}

        {/* Accounts Tab */}
        {activeTab === 'accounts' && (
          <div className="tab-content">
            <h3>My Accounts</h3>
            {loading ? (
              <p>Loading accounts...</p>
            ) : accounts.length === 0 ? (
              <p>No accounts found. Create your first account!</p>
            ) : (
              <div className="accounts-grid">
                {accounts.map((account) => (
                  <div key={account.accountNumber} className="account-card">
                    <div className="account-header">
                      <h4>{account.accountHolderName}</h4>
                      <span className="account-type">{account.accountType}</span>
                    </div>
                    <p className="account-number">
                      Account: {account.accountNumber}
                    </p>
                    <p className="account-balance">
                      Balance: ${account.balance.toFixed(2)}
                    </p>
                    <button
                      onClick={() => handleViewTransactions(account.accountNumber)}
                      className="btn-secondary"
                    >
                      View Transactions
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* Create Account Tab */}
        {activeTab === 'create' && (
          <div className="tab-content">
            <h3>Create New Account</h3>
            <form onSubmit={handleCreateAccount} className="form">
              <div className="form-group">
                <label>Account Number</label>
                <input
                  type="text"
                  value={newAccount.accountNumber}
                  onChange={(e) =>
                    setNewAccount({ ...newAccount, accountNumber: e.target.value })
                  }
                  required
                  placeholder="e.g., ACC001"
                />
              </div>

              <div className="form-group">
                <label>Account Holder Name</label>
                <input
                  type="text"
                  value={newAccount.accountHolderName}
                  onChange={(e) =>
                    setNewAccount({ ...newAccount, accountHolderName: e.target.value })
                  }
                  required
                  placeholder="Enter full name"
                />
              </div>

              <div className="form-group">
                <label>Initial Balance</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  value={newAccount.balance}
                  onChange={(e) =>
                    setNewAccount({ ...newAccount, balance: e.target.value })
                  }
                  required
                  placeholder="0.00"
                />
              </div>

              <div className="form-group">
                <label>Account Type</label>
                <select
                  value={newAccount.accountType}
                  onChange={(e) =>
                    setNewAccount({ ...newAccount, accountType: e.target.value })
                  }
                >
                  <option value="SAVINGS">Savings</option>
                  <option value="CHECKING">Checking</option>
                  <option value="BUSINESS">Business</option>
                </select>
              </div>

              <button type="submit" className="btn-primary" disabled={loading}>
                {loading ? 'Creating...' : 'Create Account'}
              </button>
            </form>
          </div>
        )}

        {/* Transfer Tab */}
        {activeTab === 'transfer' && (
          <div className="tab-content">
            <h3>Transfer Money</h3>
            <form onSubmit={handleTransfer} className="form">
              <div className="form-group">
                <label>From Account</label>
                <input
                  type="text"
                  value={transferForm.fromAccount}
                  onChange={(e) =>
                    setTransferForm({ ...transferForm, fromAccount: e.target.value })
                  }
                  required
                  placeholder="Source account number"
                />
              </div>

              <div className="form-group">
                <label>To Account</label>
                <input
                  type="text"
                  value={transferForm.toAccount}
                  onChange={(e) =>
                    setTransferForm({ ...transferForm, toAccount: e.target.value })
                  }
                  required
                  placeholder="Destination account number"
                />
              </div>

              <div className="form-group">
                <label>Amount</label>
                <input
                  type="number"
                  step="0.01"
                  min="0.01"
                  value={transferForm.amount}
                  onChange={(e) =>
                    setTransferForm({ ...transferForm, amount: e.target.value })
                  }
                  required
                  placeholder="0.00"
                />
              </div>

              <button type="submit" className="btn-primary" disabled={loading}>
                {loading ? 'Processing...' : 'Transfer'}
              </button>
            </form>
          </div>
        )}

        {/* Transactions Tab */}
        {activeTab === 'transactions' && (
          <div className="tab-content">
            <h3>Transaction History - {selectedAccount}</h3>
            <button
              onClick={() => {
                setActiveTab('accounts');
                setSelectedAccount(null);
                setTransactions([]);
              }}
              className="btn-secondary"
            >
              Back to Accounts
            </button>
            {loading ? (
              <p>Loading transactions...</p>
            ) : transactions.length === 0 ? (
              <p>No transactions found for this account.</p>
            ) : (
              <div className="transactions-table">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Type</th>
                      <th>From</th>
                      <th>To</th>
                      <th>Amount</th>
                      <th>Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.map((txn) => (
                      <tr key={txn.id}>
                        <td>{txn.id}</td>
                        <td>
                          <span className={`txn-type ${txn.transactionType.toLowerCase()}`}>
                            {txn.transactionType}
                          </span>
                        </td>
                        <td>{txn.fromAccount || '-'}</td>
                        <td>{txn.toAccount || '-'}</td>
                        <td className={txn.transactionType === 'CREDIT' ? 'credit' : 'debit'}>
                          ${txn.amount.toFixed(2)}
                        </td>
                        <td>{new Date(txn.timestamp).toLocaleString()}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

export default Dashboard;
