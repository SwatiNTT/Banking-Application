package com.example.demo.service;

import com.example.demo.dto.AccountDTO;
import com.example.demo.dto.TransferRequest;
import com.example.demo.dto.TransferResponse;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.exception.InsufficientBalanceException;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Bank Service Unit Tests")
class BankServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private BankService bankService;

    private Account fromAccount;
    private Account toAccount;
    private TransferRequest transferRequest;

    @BeforeEach
    void setUp() {
        // Setup test data
        fromAccount = new Account();
        fromAccount.setId(1L);
        fromAccount.setAccountNumber("ACC001");
        fromAccount.setAccountHolderName("John Doe");
        fromAccount.setBalance(new BigDecimal("5000.00"));
        fromAccount.setAccountType("SAVINGS");
        fromAccount.setVersion(0L);

        toAccount = new Account();
        toAccount.setId(2L);
        toAccount.setAccountNumber("ACC002");
        toAccount.setAccountHolderName("Jane Smith");
        toAccount.setBalance(new BigDecimal("3000.00"));
        toAccount.setAccountType("CHECKING");
        toAccount.setVersion(0L);

        transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber("ACC001");
        transferRequest.setToAccountNumber("ACC002");
        transferRequest.setAmount(new BigDecimal("1000.00"));
        transferRequest.setDescription("Test transfer");
    }

    // ========== Transfer Tests ==========

    @Test
    @DisplayName("Should successfully transfer money between accounts")
    void testTransferAmount_Success() {
        // Arrange
        when(accountRepository.findByAccountNumberWithLock("ACC001"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumberWithLock("ACC002"))
                .thenReturn(Optional.of(toAccount));
        
        Transaction savedTransaction = new Transaction();
        savedTransaction.setId(1L);
        savedTransaction.setTransactionDate(LocalDateTime.now());
        savedTransaction.setStatus("SUCCESS");
        
        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(savedTransaction);

        // Act
        TransferResponse response = bankService.transferAmount(transferRequest);

        // Assert
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("Transfer completed successfully", response.getMessage());
        assertEquals(new BigDecimal("4000.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("4000.00"), toAccount.getBalance());
        
        verify(accountRepository, times(2)).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Should throw exception when transfer amount is zero")
    void testTransferAmount_ZeroAmount() {
        // Arrange
        transferRequest.setAmount(BigDecimal.ZERO);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bankService.transferAmount(transferRequest)
        );
        
        assertEquals("Transfer amount must be greater than zero", exception.getMessage());
        verify(accountRepository, never()).findByAccountNumberWithLock(anyString());
    }

    @Test
    @DisplayName("Should throw exception when transfer amount is negative")
    void testTransferAmount_NegativeAmount() {
        // Arrange
        transferRequest.setAmount(new BigDecimal("-100.00"));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bankService.transferAmount(transferRequest)
        );
        
        assertEquals("Transfer amount must be greater than zero", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when source account not found")
    void testTransferAmount_SourceAccountNotFound() {
        // Arrange
        when(accountRepository.findByAccountNumberWithLock("ACC001"))
                .thenReturn(Optional.empty());

        // Act & Assert
        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> bankService.transferAmount(transferRequest)
        );
        
        assertTrue(exception.getMessage().contains("Source account not found"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Should throw exception when destination account not found")
    void testTransferAmount_DestinationAccountNotFound() {
        // Arrange
        when(accountRepository.findByAccountNumberWithLock("ACC001"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumberWithLock("ACC002"))
                .thenReturn(Optional.empty());

        // Act & Assert
        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> bankService.transferAmount(transferRequest)
        );
        
        assertTrue(exception.getMessage().contains("Destination account not found"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Should throw exception when transferring to same account")
    void testTransferAmount_SameAccount() {
        // Arrange
        transferRequest.setToAccountNumber("ACC001");
        when(accountRepository.findByAccountNumberWithLock("ACC001"))
                .thenReturn(Optional.of(fromAccount))
                .thenReturn(Optional.of(fromAccount));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bankService.transferAmount(transferRequest)
        );
        
        assertEquals("Cannot transfer to the same account", exception.getMessage());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Should throw exception when insufficient balance")
    void testTransferAmount_InsufficientBalance() {
        // Arrange
        transferRequest.setAmount(new BigDecimal("10000.00")); // More than available
        
        when(accountRepository.findByAccountNumberWithLock("ACC001"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumberWithLock("ACC002"))
                .thenReturn(Optional.of(toAccount));
        
        Transaction failedTransaction = new Transaction();
        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(failedTransaction);

        // Act & Assert
        InsufficientBalanceException exception = assertThrows(
                InsufficientBalanceException.class,
                () -> bankService.transferAmount(transferRequest)
        );
        
        assertTrue(exception.getMessage().contains("Insufficient balance"));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(accountRepository, never()).save(any(Account.class));
    }

    // ========== Account Creation Tests ==========

    @Test
    @DisplayName("Should successfully create new account")
    void testCreateAccount_Success() {
        // Arrange
        Account newAccount = new Account();
        newAccount.setAccountNumber("ACC003");
        newAccount.setAccountHolderName("Test User");
        newAccount.setBalance(new BigDecimal("1000.00"));

        when(accountRepository.existsByAccountNumber("ACC003")).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(newAccount);

        // Act
        AccountDTO result = bankService.createAccount(newAccount);

        // Assert
        assertNotNull(result);
        assertEquals("ACC003", result.getAccountNumber());
        assertEquals("Test User", result.getAccountHolderName());
        assertEquals(new BigDecimal("1000.00"), result.getBalance());
        
        verify(accountRepository, times(1)).save(newAccount);
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate account")
    void testCreateAccount_DuplicateAccount() {
        // Arrange
        Account newAccount = new Account();
        newAccount.setAccountNumber("ACC001");
        newAccount.setAccountHolderName("Test User");
        newAccount.setBalance(new BigDecimal("1000.00"));

        when(accountRepository.existsByAccountNumber("ACC001")).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bankService.createAccount(newAccount)
        );
        
        assertTrue(exception.getMessage().contains("Account already exists"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    // ========== Get Account Tests ==========

    @Test
    @DisplayName("Should successfully retrieve account by number")
    void testGetAccountByNumber_Success() {
        // Arrange
        when(accountRepository.findByAccountNumber("ACC001"))
                .thenReturn(Optional.of(fromAccount));

        // Act
        AccountDTO result = bankService.getAccountByNumber("ACC001");

        // Assert
        assertNotNull(result);
        assertEquals("ACC001", result.getAccountNumber());
        assertEquals("John Doe", result.getAccountHolderName());
        assertEquals(new BigDecimal("5000.00"), result.getBalance());
    }

    @Test
    @DisplayName("Should throw exception when account not found by number")
    void testGetAccountByNumber_NotFound() {
        // Arrange
        when(accountRepository.findByAccountNumber("INVALID"))
                .thenReturn(Optional.empty());

        // Act & Assert
        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> bankService.getAccountByNumber("INVALID")
        );
        
        assertTrue(exception.getMessage().contains("Account not found"));
    }

    // ========== Get All Accounts Tests ==========

    @Test
    @DisplayName("Should retrieve all accounts")
    void testGetAllAccounts_Success() {
        // Arrange
        List<Account> accounts = Arrays.asList(fromAccount, toAccount);
        when(accountRepository.findAll()).thenReturn(accounts);

        // Act
        List<AccountDTO> result = bankService.getAllAccounts();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("ACC001", result.get(0).getAccountNumber());
        assertEquals("ACC002", result.get(1).getAccountNumber());
    }

    @Test
    @DisplayName("Should return empty list when no accounts exist")
    void testGetAllAccounts_EmptyList() {
        // Arrange
        when(accountRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<AccountDTO> result = bankService.getAllAccounts();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Get Account Transactions Tests ==========

    @Test
    @DisplayName("Should retrieve transactions for account")
    void testGetAccountTransactions_Success() {
        // Arrange
        Transaction tx1 = new Transaction();
        tx1.setId(1L);
        tx1.setFromAccountNumber("ACC001");
        tx1.setToAccountNumber("ACC002");
        tx1.setAmount(new BigDecimal("1000.00"));
        tx1.setStatus("SUCCESS");

        Transaction tx2 = new Transaction();
        tx2.setId(2L);
        tx2.setFromAccountNumber("ACC003");
        tx2.setToAccountNumber("ACC001");
        tx2.setAmount(new BigDecimal("500.00"));
        tx2.setStatus("SUCCESS");

        List<Transaction> transactions = Arrays.asList(tx1, tx2);
        
        when(transactionRepository.findByFromAccountNumberOrToAccountNumber("ACC001", "ACC001"))
                .thenReturn(transactions);

        // Act
        List<Transaction> result = bankService.getAccountTransactions("ACC001");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());
    }

    @Test
    @DisplayName("Should return empty list when no transactions exist")
    void testGetAccountTransactions_EmptyList() {
        // Arrange
        when(transactionRepository.findByFromAccountNumberOrToAccountNumber("ACC001", "ACC001"))
                .thenReturn(Arrays.asList());

        // Act
        List<Transaction> result = bankService.getAccountTransactions("ACC001");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
