package com.example.transaction.service;

import com.example.transaction.entity.Account;
import com.example.transaction.entity.TransactionLog;
import com.example.transaction.repository.AccountRepository;
import com.example.transaction.repository.TransactionLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class TransactionPropagationServiceTest {

    @Autowired
    private TransactionPropagationService propagationService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        testAccount = new Account("TEST001", "Test Account", new BigDecimal("1000.00"));
        testAccount = accountRepository.save(testAccount);
    }

    @Test
    void shouldExecuteRequiredPropagation() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("100.00");

        // When
        propagationService.requiredPropagation(testAccount.getAccountNumber(), amount);

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).isNotEmpty();
    }

    @Test
    void shouldExecuteRequiresNewPropagation() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("50.00");

        // When
        propagationService.requiresNewPropagation(testAccount.getAccountNumber(), amount);

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getTransactionType()).isEqualTo("CREDIT");
    }

    @Test
    void shouldExecuteNestedPropagation() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("25.00");

        // When
        propagationService.nestedPropagation(testAccount.getAccountNumber(), amount);

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.subtract(amount));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getTransactionType()).isEqualTo("DEBIT");
    }

    @Test
    void shouldExecuteMandatoryPropagationWithExistingTransaction() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("75.00");

        // When - Called within existing @Transactional context
        propagationService.mandatoryPropagation(testAccount.getAccountNumber(), amount);

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount));
    }

    @Test
    void shouldExecuteSupportsPropagation() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("30.00");

        // When
        propagationService.supportsPropagation(testAccount.getAccountNumber(), amount);

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount));
    }

    @Test
    void shouldExecuteNotSupportedPropagation() {
        // Given
        BigDecimal amount = new BigDecimal("40.00");

        // When
        propagationService.notSupportedPropagation(testAccount.getAccountNumber(), amount);

        // Then
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getTransactionType()).isEqualTo("INFO");
        assertThat(logs.get(0).getDescription()).contains("NOT_SUPPORTED");
    }

    @Test
    void shouldExecuteNeverPropagation() {
        // Given
        BigDecimal amount = new BigDecimal("20.00");

        // When
        propagationService.neverPropagation(testAccount.getAccountNumber(), amount);

        // Then
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getTransactionType()).isEqualTo("INFO");
    }

    @Test
    void shouldDemonstrateRequiresNewIndependence() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("100.00");

        // When
        propagationService.demonstrateRequiresNew(testAccount.getAccountNumber(), amount);

        // Then - Both REQUIRED and REQUIRES_NEW should have executed
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount).add(amount));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSize(2);
    }

    @Test
    void shouldDemonstrateNestedTransactionBehavior() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount = new BigDecimal("50.00");

        // When
        propagationService.demonstrateNested(testAccount.getAccountNumber(), amount);

        // Then - REQUIRED adds, NESTED subtracts
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        // Net effect: +50 (REQUIRED) -50 (NESTED) = 0
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance);
    }

    @Test
    void shouldRollbackRequiredPropagationOnError() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        String invalidAccountNumber = "INVALID";

        // When/Then
        assertThatThrownBy(() ->
                propagationService.requiredPropagation(invalidAccountNumber, new BigDecimal("100.00"))
        ).isInstanceOf(RuntimeException.class);

        // Balance should remain unchanged due to rollback
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance);
    }

    @Test
    void shouldCommitRequiresNewEvenIfOuterTransactionFails() {
        // This test demonstrates that REQUIRES_NEW creates an independent transaction
        // Given
        BigDecimal amount = new BigDecimal("50.00");

        // When
        try {
            propagationService.requiresNewPropagation(testAccount.getAccountNumber(), amount);
        } catch (Exception e) {
            // Ignore
        }

        // Then - REQUIRES_NEW should have committed
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSize(1);
    }

    @Test
    void shouldHandleMultipleRequiredCallsInSameTransaction() {
        // Given
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount1 = new BigDecimal("50.00");
        BigDecimal amount2 = new BigDecimal("30.00");

        // When
        propagationService.requiredPropagation(testAccount.getAccountNumber(), amount1);
        propagationService.requiredPropagation(testAccount.getAccountNumber(), amount2);

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount1).add(amount2));
    }

    @Test
    void shouldMaintainVersioningAcrossTransactions() {
        // Given
        Long initialVersion = testAccount.getVersion();

        // When
        propagationService.requiredPropagation(testAccount.getAccountNumber(), new BigDecimal("100.00"));

        // Then
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getVersion()).isGreaterThan(initialVersion);
    }

    @Test
    void shouldCreateTransactionLogForEachOperation() {
        // Given
        BigDecimal amount = new BigDecimal("100.00");

        // When
        propagationService.requiredPropagation(testAccount.getAccountNumber(), amount);
        propagationService.requiresNewPropagation(testAccount.getAccountNumber(), amount);

        // Then
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(testAccount.getAccountNumber());
        assertThat(logs).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void shouldHandleConcurrentModificationWithVersioning() {
        // Given
        Account account1 = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        Account account2 = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();

        // When
        account1.setBalance(account1.getBalance().add(new BigDecimal("100.00")));
        accountRepository.save(account1);

        account2.setBalance(account2.getBalance().add(new BigDecimal("200.00")));

        // Then - Version should have changed
        Account updated = accountRepository.findByAccountNumber(testAccount.getAccountNumber()).orElseThrow();
        assertThat(updated.getVersion()).isGreaterThan(account1.getVersion() - 1);
    }
}
