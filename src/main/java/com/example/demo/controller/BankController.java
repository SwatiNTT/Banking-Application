package com.example.demo.controller;

import com.example.demo.dto.AccountDTO;
import com.example.demo.dto.TransferRequest;
import com.example.demo.dto.TransferResponse;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.service.BankService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/bank")
@RequiredArgsConstructor
public class BankController {
    
    private final BankService bankService;
    
    /**
     * Transfer money from one account to another
     * POST /api/bank/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transferMoney(@RequestBody TransferRequest request) {
        log.info("Received transfer request: from={}, to={}, amount={}", 
                request.getFromAccountNumber(), request.getToAccountNumber(), request.getAmount());
        TransferResponse response = bankService.transferAmount(request);
        log.info("Transfer completed successfully: transactionId={}", response.getTransactionId());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Create a new bank account
     * POST /api/bank/accounts
     */
    @PostMapping("/accounts")
    public ResponseEntity<AccountDTO> createAccount(@RequestBody Account account) {
        log.info("Request to create account for accountHolder={}", account.getAccountHolderName());
        AccountDTO createdAccount = bankService.createAccount(account);
        log.info("Account created successfully: accountNumber={}", createdAccount.getAccountNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
    }
    
    /**
     * Get account details by account number
     * GET /api/bank/accounts/{accountNumber}
     */
    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<AccountDTO> getAccount(@PathVariable String accountNumber) {
        log.info("Fetching account details for accountNumber={}", accountNumber);
        AccountDTO account = bankService.getAccountByNumber(accountNumber);
        log.debug("Successfully fetched account for accountNumber={}", accountNumber);
        return ResponseEntity.ok(account);
    }
    
    /**
     * Get all accounts
     * GET /api/bank/accounts
     */
    @GetMapping("/accounts")
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        log.info("Fetching all accounts");
        List<AccountDTO> accounts = bankService.getAllAccounts();
        log.debug("Fetched {} accounts", accounts.size());
        return ResponseEntity.ok(accounts);
    }
    
    /**
     * Get transaction history for an account
     * GET /api/bank/accounts/{accountNumber}/transactions
     */
    @GetMapping("/accounts/{accountNumber}/transactions")
    public ResponseEntity<List<Transaction>> getAccountTransactions(@PathVariable String accountNumber) {
        log.info("Fetching transactions for accountNumber={}", accountNumber);
        List<Transaction> transactions = bankService.getAccountTransactions(accountNumber);
        log.debug("Fetched {} transactions for accountNumber={}", transactions.size(), accountNumber);
        return ResponseEntity.ok(transactions);
    }
}
