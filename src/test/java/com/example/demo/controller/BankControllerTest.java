package com.example.demo.controller;

import com.example.demo.dto.AccountDTO;
import com.example.demo.dto.TransferRequest;
import com.example.demo.dto.TransferResponse;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.exception.InsufficientBalanceException;
import com.example.demo.service.BankService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BankController.class)
@DisplayName("Bank Controller Unit Tests")
@AutoConfigureMockMvc
class BankControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BankService bankService;

    private AccountDTO accountDTO1;
    private AccountDTO accountDTO2;
    private Account account;
    private TransferRequest transferRequest;
    private TransferResponse transferResponse;

    @BeforeEach
    void setUp() {
        accountDTO1 = new AccountDTO(
                1L,
                "ACC001",
                "John Doe",
                new BigDecimal("5000.00"),
                "SAVINGS"
        );

        accountDTO2 = new AccountDTO(
                2L,
                "ACC002",
                "Jane Smith",
                new BigDecimal("3000.00"),
                "CURRENT"
        );

        account = new Account();
        account.setAccountNumber("ACC001");
        account.setAccountHolderName("John Doe");
        account.setBalance(new BigDecimal("5000.00"));

        transferRequest = new TransferRequest();
        transferRequest.setFromAccountNumber("ACC001");
        transferRequest.setToAccountNumber("ACC002");
        transferRequest.setAmount(new BigDecimal("1000.00"));
        transferRequest.setDescription("Test transfer");

        transferResponse = new TransferResponse(
                1L,
                "ACC001",
                "ACC002",
                new BigDecimal("1000.00"),
                LocalDateTime.now(),
                "SUCCESS",
                "Transfer completed successfully"
        );
    }

    // ========== Transfer Tests ==========

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should successfully transfer money")
    void testTransferMoney_Success() throws Exception {
        // Arrange
        when(bankService.transferAmount(any(TransferRequest.class)))
                .thenReturn(transferResponse);

        // Act & Assert
        mockMvc.perform(post("/api/bank/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Transfer completed successfully"))
                .andExpect(jsonPath("$.fromAccountNumber").value("ACC001"))
                .andExpect(jsonPath("$.toAccountNumber").value("ACC002"))
                .andExpect(jsonPath("$.amount").value(1000.00));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should return 400 when insufficient balance")
    void testTransferMoney_InsufficientBalance() throws Exception {
        // Arrange
        when(bankService.transferAmount(any(TransferRequest.class)))
                .thenThrow(new InsufficientBalanceException("Insufficient balance in account: ACC001"));

        // Act & Assert
        mockMvc.perform(post("/api/bank/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient balance in account: ACC001"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should return 404 when account not found for transfer")
    void testTransferMoney_AccountNotFound() throws Exception {
        // Arrange
        when(bankService.transferAmount(any(TransferRequest.class)))
                .thenThrow(new AccountNotFoundException("Account not found: ACC999"));

        // Act & Assert
        mockMvc.perform(post("/api/bank/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found: ACC999"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should return 400 when invalid transfer amount")
    void testTransferMoney_InvalidAmount() throws Exception {
        // Arrange
        transferRequest.setAmount(BigDecimal.ZERO);
        when(bankService.transferAmount(any(TransferRequest.class)))
                .thenThrow(new IllegalArgumentException("Transfer amount must be greater than zero"));

        // Act & Assert
        mockMvc.perform(post("/api/bank/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transferRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== Create Account Tests ==========

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should successfully create account")
    void testCreateAccount_Success() throws Exception {
        // Arrange
        when(bankService.createAccount(any(Account.class)))
                .thenReturn(accountDTO1);

        // Act & Assert
        mockMvc.perform(post("/api/bank/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(account)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC001"))
                .andExpect(jsonPath("$.accountHolderName").value("John Doe"))
                .andExpect(jsonPath("$.balance").value(5000.00));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should return 400 when creating duplicate account")
    void testCreateAccount_DuplicateAccount() throws Exception {
        // Arrange
        when(bankService.createAccount(any(Account.class)))
                .thenThrow(new IllegalArgumentException("Account already exists: ACC001"));

        // Act & Assert
        mockMvc.perform(post("/api/bank/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(account)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Account already exists: ACC001"));
    }

    // ========== Get Account Tests ==========

    @Test
    @DisplayName("Should successfully get account by number")
    void testGetAccount_Success() throws Exception {
        // Arrange
        when(bankService.getAccountByNumber("ACC001"))
                .thenReturn(accountDTO1);

        // Act & Assert
        mockMvc.perform(get("/api/bank/accounts/ACC001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC001"))
                .andExpect(jsonPath("$.accountHolderName").value("John Doe"))
                .andExpect(jsonPath("$.balance").value(5000.00));
    }

    @Test
    @DisplayName("Should return 404 when account not found")
    void testGetAccount_NotFound() throws Exception {
        // Arrange
        when(bankService.getAccountByNumber("INVALID"))
                .thenThrow(new AccountNotFoundException("Account not found: INVALID"));

        // Act & Assert
        mockMvc.perform(get("/api/bank/accounts/INVALID"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found: INVALID"));
    }

    // ========== Get All Accounts Tests ==========

    @Test
    @DisplayName("Should successfully get all accounts")
    void testGetAllAccounts_Success() throws Exception {
        // Arrange
        List<AccountDTO> accounts = Arrays.asList(accountDTO1, accountDTO2);
        when(bankService.getAllAccounts()).thenReturn(accounts);

        // Act & Assert
        mockMvc.perform(get("/api/bank/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].accountNumber").value("ACC001"))
                .andExpect(jsonPath("$[1].accountNumber").value("ACC002"));
    }

    @Test
    @DisplayName("Should return empty list when no accounts exist")
    void testGetAllAccounts_EmptyList() throws Exception {
        // Arrange
        when(bankService.getAllAccounts()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/bank/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ========== Get Account Transactions Tests ==========

    @Test
    @DisplayName("Should successfully get account transactions")
    void testGetAccountTransactions_Success() throws Exception {
        // Arrange
        Transaction tx1 = new Transaction();
        tx1.setId(1L);
        tx1.setFromAccountNumber("ACC001");
        tx1.setToAccountNumber("ACC002");
        tx1.setAmount(new BigDecimal("1000.00"));
        tx1.setStatus("SUCCESS");
        tx1.setTransactionDate(LocalDateTime.now());
        tx1.setDescription("Payment");

        Transaction tx2 = new Transaction();
        tx2.setId(2L);
        tx2.setFromAccountNumber("ACC003");
        tx2.setToAccountNumber("ACC001");
        tx2.setAmount(new BigDecimal("500.00"));
        tx2.setStatus("SUCCESS");
        tx2.setTransactionDate(LocalDateTime.now());
        tx2.setDescription("Refund");

        List<Transaction> transactions = Arrays.asList(tx1, tx2);
        
        when(bankService.getAccountTransactions("ACC001"))
                .thenReturn(transactions);

        // Act & Assert
        mockMvc.perform(get("/api/bank/accounts/ACC001/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fromAccountNumber").value("ACC001"))
                .andExpect(jsonPath("$[0].toAccountNumber").value("ACC002"))
                .andExpect(jsonPath("$[0].amount").value(1000.00))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].fromAccountNumber").value("ACC003"))
                .andExpect(jsonPath("$[1].toAccountNumber").value("ACC001"))
                .andExpect(jsonPath("$[1].amount").value(500.00));
    }

    @Test
    @DisplayName("Should return empty list when no transactions exist")
    void testGetAccountTransactions_EmptyList() throws Exception {
        // Arrange
        when(bankService.getAccountTransactions(anyString()))
                .thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/bank/accounts/ACC001/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    @DisplayName("Should handle invalid JSON in request body")
    void testCreateAccount_InvalidJson() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/bank/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void testGetAccount() throws Exception {
        mockMvc.perform(get("/api/accounts/1"))
               .andExpect(status().isOk());
    }

}
