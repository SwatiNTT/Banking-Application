package com.example.demo.integration;

import com.example.demo.dto.TransferRequest;
import com.example.demo.entity.Account;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Bank Integration Tests")
class BankIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        // Clean database before each test
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
    }

    // ========== End-to-End Transfer Flow ==========

    @Test
    @DisplayName("Should complete full transfer flow successfully")
    void testCompleteTransferFlow() throws Exception {
        // Step 1: Create first account
        Account account1 = new Account();
        account1.setAccountNumber("ACC001");
        account1.setAccountHolderName("John Doe");
        account1.setBalance(new BigDecimal("5000.00"));
        account1.setAccountType("SAVINGS");

        mockMvc.perform(post("/api/bank/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(account1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC001"))
                .andExpect(jsonPath("$.balance").value(5000.00));

        // Step 2: Create second account
        Account account2 = new Account();
        account2.setAccountNumber("ACC002");
        account2.setAccountHolderName("Jane Smith");
        account2.setBalance(new BigDecimal("3000.00"));
        account2.setAccountType("CHECKING");

        mockMvc.perform(post("/api/bank/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(account2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC002"))
                .andExpect(jsonPath("$.balance").value(3000.00));

        // Step 3: Verify both accounts exist
        mockMvc.perform(get("/api/bank/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Step 4: Transfer money
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber("ACC001");
        transferRequest.setToAccountNumber("ACC002");
        transferRequest.setAmount(new BigDecimal("1000.00"));
        transferRequest.setDescription("Test transfer");

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.amount").value(1000.00));

        // Step 5: Verify updated balances
        mockMvc.perform(get("/api/bank/accounts/ACC001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(4000.00));

        mockMvc.perform(get("/api/bank/accounts/ACC002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(4000.00));

        // Step 6: Verify transaction history
        mockMvc.perform(get("/api/bank/accounts/ACC001/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fromAccountNumber").value("ACC001"))
                .andExpect(jsonPath("$[0].toAccountNumber").value("ACC002"))
                .andExpect(jsonPath("$[0].amount").value(1000.00))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));

        // Verify database state
        Account updatedAccount1 = accountRepository.findByAccountNumber("ACC001").orElseThrow();
        Account updatedAccount2 = accountRepository.findByAccountNumber("ACC002").orElseThrow();
        
        assertEquals(new BigDecimal("4000.00"), updatedAccount1.getBalance());
        assertEquals(new BigDecimal("4000.00"), updatedAccount2.getBalance());
        assertEquals(1, transactionRepository.count());
    }

    @Test
    @DisplayName("Should handle multiple sequential transfers correctly")
    void testMultipleSequentialTransfers() throws Exception {
        // Create accounts
        createAccount("ACC001", "User 1", "10000.00");
        createAccount("ACC002", "User 2", "5000.00");
        createAccount("ACC003", "User 3", "2000.00");

        // Transfer 1: ACC001 -> ACC002 (1000)
        performTransfer("ACC001", "ACC002", "1000.00", "Transfer 1");
        verifyBalance("ACC001", 9000.00);
        verifyBalance("ACC002", 6000.00);

        // Transfer 2: ACC002 -> ACC003 (500)
        performTransfer("ACC002", "ACC003", "500.00", "Transfer 2");
        verifyBalance("ACC002", 5500.00);
        verifyBalance("ACC003", 2500.00);

        // Transfer 3: ACC003 -> ACC001 (1500)
        performTransfer("ACC003", "ACC001", "1500.00", "Transfer 3");
        verifyBalance("ACC003", 1000.00);
        verifyBalance("ACC001", 10500.00);

        // Verify total transactions
        assertEquals(3, transactionRepository.count());
    }

    @Test
    @DisplayName("Should prevent transfer when insufficient balance")
    void testInsufficientBalanceScenario() throws Exception {
        // Create accounts
        createAccount("ACC001", "User 1", "1000.00");
        createAccount("ACC002", "User 2", "500.00");

        // Attempt transfer with insufficient funds
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber("ACC001");
        transferRequest.setToAccountNumber("ACC002");
        transferRequest.setAmount(new BigDecimal("2000.00"));
        transferRequest.setDescription("Insufficient funds test");

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Insufficient balance")));

        // Verify balances unchanged
        verifyBalance("ACC001", 1000.00);
        verifyBalance("ACC002", 500.00);
    }

    @Test
    @DisplayName("Should prevent duplicate account creation")
    void testDuplicateAccountPrevention() throws Exception {
        // Create first account
        createAccount("ACC001", "User 1", "1000.00");

        // Attempt to create duplicate
        Account duplicateAccount = new Account();
        duplicateAccount.setAccountNumber("ACC001");
        duplicateAccount.setAccountHolderName("Another User");
        duplicateAccount.setBalance(new BigDecimal("2000.00"));
        duplicateAccount.setAccountType("CHECKING");

        mockMvc.perform(post("/api/bank/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateAccount)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Account already exists")));

        // Verify only one account exists
        assertEquals(1, accountRepository.count());
    }

    @Test
    @DisplayName("Should handle account not found scenarios")
    void testAccountNotFoundScenarios() throws Exception {
        // Create only one account
        createAccount("ACC001", "User 1", "1000.00");

        // Test 1: Get non-existent account
        mockMvc.perform(get("/api/bank/accounts/INVALID"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Account not found")));

        // Test 2: Transfer from non-existent account
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber("INVALID");
        transferRequest.setToAccountNumber("ACC001");
        transferRequest.setAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));

        // Test 3: Transfer to non-existent account
        transferRequest.setFromAccountNumber("ACC001");
        transferRequest.setToAccountNumber("INVALID");

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    @DisplayName("Should record failed transaction attempts")
    void testFailedTransactionRecording() throws Exception {
        // Create accounts
        createAccount("ACC001", "User 1", "100.00");
        createAccount("ACC002", "User 2", "500.00");

        // Attempt transfer with insufficient funds
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber("ACC001");
        transferRequest.setToAccountNumber("ACC002");
        transferRequest.setAmount(new BigDecimal("200.00"));
        transferRequest.setDescription("Failed transfer test");

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isBadRequest());

        // Verify failed transaction is recorded
        long failedTransactions = transactionRepository.findAll().stream()
                .filter(t -> "FAILED".equals(t.getStatus()))
                .count();
        
        assertEquals(1, failedTransactions);
    }

    @Test
    @DisplayName("Should track transaction history correctly")
    void testTransactionHistory() throws Exception {
        // Create accounts
        createAccount("ACC001", "User 1", "5000.00");
        createAccount("ACC002", "User 2", "3000.00");
        createAccount("ACC003", "User 3", "2000.00");

        // Perform multiple transfers involving ACC001
        performTransfer("ACC001", "ACC002", "1000.00", "Payment 1");
        performTransfer("ACC003", "ACC001", "500.00", "Payment 2");
        performTransfer("ACC001", "ACC003", "200.00", "Payment 3");

        // Check ACC001 transaction history (should have 3 transactions)
        mockMvc.perform(get("/api/bank/accounts/ACC001/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].status", everyItem(is("SUCCESS"))));

        // Check ACC002 transaction history (should have 1 transaction)
        mockMvc.perform(get("/api/bank/accounts/ACC002/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Check ACC003 transaction history (should have 2 transactions)
        mockMvc.perform(get("/api/bank/accounts/ACC003/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Should validate transfer amount constraints")
    void testTransferAmountValidation() throws Exception {
        // Create accounts
        createAccount("ACC001", "User 1", "1000.00");
        createAccount("ACC002", "User 2", "500.00");

        // Test zero amount
        TransferRequest zeroTransfer = new TransferRequest();
        zeroTransfer.setFromAccountNumber("ACC001");
        zeroTransfer.setToAccountNumber("ACC002");
        zeroTransfer.setAmount(BigDecimal.ZERO);

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(zeroTransfer)))
                .andExpect(status().isBadRequest());

        // Test negative amount
        TransferRequest negativeTransfer = new TransferRequest();
        negativeTransfer.setFromAccountNumber("ACC001");
        negativeTransfer.setToAccountNumber("ACC002");
        negativeTransfer.setAmount(new BigDecimal("-100.00"));

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(negativeTransfer)))
                .andExpect(status().isBadRequest());
    }

    // ========== Helper Methods ==========

    private void createAccount(String accountNumber, String holderName, String balance) throws Exception {
        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountHolderName(holderName);
        account.setBalance(new BigDecimal(balance));
        account.setAccountType("SAVINGS");

        mockMvc.perform(post("/api/bank/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(account)))
                .andExpect(status().isCreated());
    }

    private void performTransfer(String from, String to, String amount, String description) throws Exception {
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber(from);
        transferRequest.setToAccountNumber(to);
        transferRequest.setAmount(new BigDecimal(amount));
        transferRequest.setDescription(description);

        mockMvc.perform(post("/api/bank/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isOk());
    }

    private void verifyBalance(String accountNumber, double expectedBalance) throws Exception {
        mockMvc.perform(get("/api/bank/accounts/" + accountNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(expectedBalance));
    }
}
