package com.example.demo.service;

import com.example.demo.dto.AccountDTO;
import com.example.demo.dto.TransferRequest;
import com.example.demo.dto.TransferResponse;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
//import com.example.demo.entity.User;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.exception.InsufficientBalanceException;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
//import com.example.demo.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankService {
    
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    //private final UserRepository userRepository;
    
    @Transactional
    public TransferResponse transferAmount(TransferRequest request) {
        log.info("Starting transfer: from={}, to={}, amount={}", 
                request.getFromAccountNumber(), request.getToAccountNumber(), request.getAmount());
        
        // Validate transfer amount
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Invalid transfer amount: {}", request.getAmount());
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
        
        // Get source account with pessimistic lock to prevent concurrent modifications
        Account fromAccount = accountRepository.findByAccountNumberWithLock(request.getFromAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Source account not found: " + request.getFromAccountNumber()));
        
        // Get destination account with pessimistic lock
        Account toAccount = accountRepository.findByAccountNumberWithLock(request.getToAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Destination account not found: " + request.getToAccountNumber()));
        
        log.debug("Accounts locked for transfer: from={}, to={}", 
                fromAccount.getAccountNumber(), toAccount.getAccountNumber());
        
        // Check if same account
        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())) {
            log.error("Attempt to transfer to same account: {}", fromAccount.getAccountNumber());
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        
        // Check sufficient balance
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            log.warn("Insufficient balance: account={}, balance={}, requested={}", 
                    fromAccount.getAccountNumber(), fromAccount.getBalance(), request.getAmount());
            // Record failed transaction
            Transaction failedTransaction = createTransaction(request, "FAILED");
            transactionRepository.save(failedTransaction);
            
            throw new InsufficientBalanceException(
                    "Insufficient balance in account: " + request.getFromAccountNumber());
        }
        
        // Perform the transfer
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        log.debug("Account balances updated successfully");
        
        // Record successful transaction
        Transaction transaction = createTransaction(request, "SUCCESS");
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        log.info("Transfer completed successfully: transactionId={}, from={}, to={}, amount={}", 
                savedTransaction.getId(), request.getFromAccountNumber(), 
                request.getToAccountNumber(), request.getAmount());
        
        // Create response
        return new TransferResponse(
                savedTransaction.getId(),
                request.getFromAccountNumber(),
                request.getToAccountNumber(),
                request.getAmount(),
                savedTransaction.getTransactionDate(),
                "SUCCESS",
                "Transfer completed successfully"
        );
    }
    
    private Transaction createTransaction(TransferRequest request, String status) {
        // Get account type from the source account
        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElse(null);
        
        Transaction transaction = new Transaction();
        transaction.setFromAccountNumber(request.getFromAccountNumber());
        transaction.setToAccountNumber(request.getToAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(status);
        transaction.setDescription(request.getDescription());
        transaction.setAccountType(fromAccount != null ? fromAccount.getAccountType() : null);
        return transaction;
    }
    
    public AccountDTO createAccount(Account account) {
        log.info("Creating new account: accountNumber={}, accountHolder={}", 
                account.getAccountNumber(), account.getAccountHolderName());
        
        if (accountRepository.existsByAccountNumber(account.getAccountNumber())) {
            log.error("Account already exists: {}", account.getAccountNumber());
            throw new IllegalArgumentException("Account already exists: " + account.getAccountNumber());
        }
    //     User user = userRepository.findById(userId)
    //         .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

    // // set the user on the account
    // account.setUser(user);
        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully: id={}, accountNumber={}", 
                savedAccount.getId(), savedAccount.getAccountNumber());
        return convertToDTO(savedAccount);
    }
    
    public AccountDTO getAccountByNumber(String accountNumber) {
        log.debug("Fetching account: accountNumber={}", accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
        return convertToDTO(account);
    }
    
    public List<AccountDTO> getAllAccounts() {
        log.debug("Fetching all accounts");
        List<AccountDTO> accounts = accountRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        log.debug("Retrieved {} accounts", accounts.size());
        return accounts;
    }
    
    public List<Transaction> getAccountTransactions(String accountNumber) {
        log.debug("Fetching transactions for account: {}", accountNumber);
        List<Transaction> transactions = transactionRepository.findByFromAccountNumberOrToAccountNumber(accountNumber, accountNumber);
        log.debug("Retrieved {} transactions for account: {}", transactions.size(), accountNumber);
        return transactions;
    }
    
    private AccountDTO convertToDTO(Account account) {
        return new AccountDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getBalance(),
                account.getAccountType()
        );
    }
}
