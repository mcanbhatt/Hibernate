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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionIsolationControllerTest {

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

        testAccount = new Account("ISOL001", "Isolation Test Account", new BigDecimal("3000.00"));
        testAccount = accountRepository.save(testAccount);
    }

    @Test
    void shouldTestReadUncommittedIsolation() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/read-uncommitted")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationType").value("READ_UNCOMMITTED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.balance").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldTestReadCommittedIsolation() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/read-committed")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationType").value("READ_COMMITTED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void shouldTestRepeatableReadIsolation() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/repeatable-read")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationType").value("REPEATABLE_READ"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void shouldTestSerializableIsolation() throws Exception {
        mockMvc.perform(post("/api/transaction/isolation/serializable")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "200.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationType").value("SERIALIZABLE"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void shouldTestDemoReadCommitted() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/demo/read-committed")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationType").value("DEMO_READ_COMMITTED"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldTestDemoRepeatableRead() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/demo/repeatable-read")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationType").value("DEMO_REPEATABLE_READ"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldGetIsolationLevelsInfo() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isolationLevels").exists())
                .andExpect(jsonPath("$.isolationLevels.READ_UNCOMMITTED").exists())
                .andExpect(jsonPath("$.isolationLevels.READ_COMMITTED").exists())
                .andExpect(jsonPath("$.isolationLevels.REPEATABLE_READ").exists())
                .andExpect(jsonPath("$.isolationLevels.SERIALIZABLE").exists())
                .andExpect(jsonPath("$.description").exists());
    }

    @Test
    void shouldReturnErrorForInvalidAccountInReadUncommitted() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/read-uncommitted")
                        .param("accountNumber", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnErrorForInvalidAccountInReadCommitted() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/read-committed")
                        .param("accountNumber", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void shouldReturnErrorForInvalidAccountInRepeatableRead() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/repeatable-read")
                        .param("accountNumber", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void shouldReturnErrorForInvalidAccountInSerializable() throws Exception {
        mockMvc.perform(post("/api/transaction/isolation/serializable")
                        .param("accountNumber", "INVALID")
                        .param("amount", "100.00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void shouldHandleMissingAccountNumberParameter() throws Exception {
        mockMvc.perform(get("/api/transaction/isolation/read-uncommitted"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleMissingAmountParameterInSerializable() throws Exception {
        mockMvc.perform(post("/api/transaction/isolation/serializable")
                        .param("accountNumber", testAccount.getAccountNumber()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleNegativeAmountInSerializable() throws Exception {
        mockMvc.perform(post("/api/transaction/isolation/serializable")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "-100.00"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldHandleZeroAmountInSerializable() throws Exception {
        mockMvc.perform(post("/api/transaction/isolation/serializable")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "0.00"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldHandleLargeAmountInSerializable() throws Exception {
        mockMvc.perform(post("/api/transaction/isolation/serializable")
                        .param("accountNumber", testAccount.getAccountNumber())
                        .param("amount", "999999.99"))
                .andExpect(status().isOk());
    }
}
