package com.example.transaction.controller;

import com.example.transaction.entity.Account;
import com.example.transaction.repository.AccountRepository;
import com.example.transaction.repository.TransactionLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionPropagationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        testAccount = new Account("PROP001", "Propagation Test Account", new BigDecimal("5000.00"));
        testAccount = accountRepository.save(testAccount);
    }

    @Test
    void shouldTestRequiredPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("REQUIRED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldTestRequiresNewPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/requires-new")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "50.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("REQUIRES_NEW"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestNestedPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/nested")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "25.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("NESTED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestMandatoryPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/mandatory")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "75.00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.propagationType").value("MANDATORY"))
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void shouldTestSupportsPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/supports")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "30.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("SUPPORTS"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestNotSupportedPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/not-supported")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "40.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("NOT_SUPPORTED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestNeverPropagation() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/never")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "20.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("NEVER"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestDemoRequiresNew() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/demo/requires-new")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("DEMO_REQUIRES_NEW"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestDemoNested() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/demo/nested")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "50.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propagationType").value("DEMO_NESTED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldReturnErrorForInvalidAccount() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("accountNumber", "INVALID")
                        .param("amount", "100.00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldHandleNegativeAmount() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "-100.00"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldHandleZeroAmount() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "0.00"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldHandleLargeAmount() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "999999.99"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldHandleMissingAccountNumberParameter() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("amount", "100.00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleMissingAmountParameter() throws Exception {
        mockMvc.perform(post("/api/transaction/propagation/required")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isBadRequest());
    }
}
