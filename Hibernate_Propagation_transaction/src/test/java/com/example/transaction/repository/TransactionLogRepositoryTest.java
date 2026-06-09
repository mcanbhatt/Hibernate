package com.example.transaction.repository;

import com.example.transaction.entity.TransactionLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TransactionLogRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    private TransactionLog testLog;

    @BeforeEach
    void setUp() {
        testLog = new TransactionLog("ACC001", "CREDIT",
                new BigDecimal("100.00"), "SUCCESS", "Test transaction");
    }

    @Test
    void shouldSaveTransactionLog() {
        // When
        TransactionLog saved = transactionLogRepository.save(testLog);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getAccountNumber()).isEqualTo("ACC001");
        assertThat(saved.getTransactionType()).isEqualTo("CREDIT");
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(saved.getStatus()).isEqualTo("SUCCESS");
        assertThat(saved.getDescription()).isEqualTo("Test transaction");
        assertThat(saved.getTimestamp()).isNotNull();
    }

    @Test
    void shouldFindTransactionLogById() {
        // Given
        TransactionLog saved = entityManager.persistAndFlush(testLog);
        entityManager.clear();

        // When
        Optional<TransactionLog> found = transactionLogRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getAccountNumber()).isEqualTo("ACC001");
        assertThat(found.get().getTransactionType()).isEqualTo("CREDIT");
    }

    @Test
    void shouldFindTransactionLogsByAccountNumber() {
        // Given
        TransactionLog log2 = new TransactionLog("ACC001", "DEBIT",
                new BigDecimal("50.00"), "SUCCESS", "Second transaction");
        TransactionLog log3 = new TransactionLog("ACC002", "CREDIT",
                new BigDecimal("200.00"), "SUCCESS", "Different account");

        entityManager.persist(testLog);
        entityManager.persist(log2);
        entityManager.persist(log3);
        entityManager.flush();

        // When
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber("ACC001");

        // Then
        assertThat(logs).hasSize(2);
        assertThat(logs).extracting(TransactionLog::getAccountNumber)
                .containsOnly("ACC001");
        assertThat(logs).extracting(TransactionLog::getTransactionType)
                .containsExactlyInAnyOrder("CREDIT", "DEBIT");
    }

    @Test
    void shouldFindTransactionLogsByAccountNumberOrderedByTimestamp() {
        // Given
        TransactionLog log1 = new TransactionLog("ACC001", "CREDIT",
                new BigDecimal("100.00"), "SUCCESS", "First");
        log1.setTimestamp(LocalDateTime.now().minusHours(2));

        TransactionLog log2 = new TransactionLog("ACC001", "DEBIT",
                new BigDecimal("50.00"), "SUCCESS", "Second");
        log2.setTimestamp(LocalDateTime.now().minusHours(1));

        TransactionLog log3 = new TransactionLog("ACC001", "CREDIT",
                new BigDecimal("75.00"), "SUCCESS", "Third");
        log3.setTimestamp(LocalDateTime.now());

        entityManager.persist(log1);
        entityManager.persist(log2);
        entityManager.persist(log3);
        entityManager.flush();

        // When
        List<TransactionLog> logs = transactionLogRepository
                .findByAccountNumberOrderByTimestampDesc("ACC001");

        // Then
        assertThat(logs).hasSize(3);
        assertThat(logs.get(0).getDescription()).isEqualTo("Third");
        assertThat(logs.get(1).getDescription()).isEqualTo("Second");
        assertThat(logs.get(2).getDescription()).isEqualTo("First");
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactionsFound() {
        // When
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber("NONEXISTENT");

        // Then
        assertThat(logs).isEmpty();
    }

    @Test
    void shouldFindAllTransactionLogs() {
        // Given
        TransactionLog log2 = new TransactionLog("ACC002", "DEBIT",
                new BigDecimal("200.00"), "FAILED", "Failed transaction");
        entityManager.persist(testLog);
        entityManager.persist(log2);
        entityManager.flush();

        // When
        List<TransactionLog> logs = transactionLogRepository.findAll();

        // Then
        assertThat(logs).hasSize(2);
        assertThat(logs).extracting(TransactionLog::getStatus)
                .containsExactlyInAnyOrder("SUCCESS", "FAILED");
    }

    @Test
    void shouldDeleteTransactionLog() {
        // Given
        TransactionLog saved = entityManager.persistAndFlush(testLog);
        Long logId = saved.getId();

        // When
        transactionLogRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<TransactionLog> found = transactionLogRepository.findById(logId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldHandleMultipleTransactionTypes() {
        // Given
        TransactionLog credit = new TransactionLog("ACC001", "CREDIT",
                new BigDecimal("100.00"), "SUCCESS", "Credit");
        TransactionLog debit = new TransactionLog("ACC001", "DEBIT",
                new BigDecimal("50.00"), "SUCCESS", "Debit");
        TransactionLog info = new TransactionLog("ACC001", "INFO",
                BigDecimal.ZERO, "SUCCESS", "Info");

        entityManager.persist(credit);
        entityManager.persist(debit);
        entityManager.persist(info);
        entityManager.flush();

        // When
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber("ACC001");

        // Then
        assertThat(logs).hasSize(3);
        assertThat(logs).extracting(TransactionLog::getTransactionType)
                .containsExactlyInAnyOrder("CREDIT", "DEBIT", "INFO");
    }

    @Test
    void shouldHandleFailedTransactionStatus() {
        // Given
        TransactionLog failedLog = new TransactionLog("ACC001", "DEBIT",
                new BigDecimal("1000.00"), "FAILED", "Insufficient funds");

        // When
        TransactionLog saved = transactionLogRepository.save(failedLog);

        // Then
        assertThat(saved.getStatus()).isEqualTo("FAILED");
        assertThat(saved.getDescription()).isEqualTo("Insufficient funds");
    }

    @Test
    void shouldAutoSetTimestamp() {
        // Given
        LocalDateTime beforeSave = LocalDateTime.now().minusSeconds(1);

        // When
        TransactionLog saved = transactionLogRepository.save(testLog);
        LocalDateTime afterSave = LocalDateTime.now().plusSeconds(1);

        // Then
        assertThat(saved.getTimestamp()).isNotNull();
        assertThat(saved.getTimestamp()).isAfter(beforeSave);
        assertThat(saved.getTimestamp()).isBefore(afterSave);
    }

    @Test
    void shouldHandleNullDescription() {
        // Given
        TransactionLog logWithoutDesc = new TransactionLog();
        logWithoutDesc.setAccountNumber("ACC001");
        logWithoutDesc.setTransactionType("CREDIT");
        logWithoutDesc.setAmount(new BigDecimal("100.00"));
        logWithoutDesc.setStatus("SUCCESS");
        logWithoutDesc.setTimestamp(LocalDateTime.now());
        logWithoutDesc.setDescription(null);

        // When
        TransactionLog saved = transactionLogRepository.save(logWithoutDesc);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getDescription()).isNull();
    }

    @Test
    void shouldHandleLargeAmounts() {
        // Given
        TransactionLog largeAmountLog = new TransactionLog("ACC001", "CREDIT",
                new BigDecimal("999999999999999.99"), "SUCCESS", "Large transaction");

        // When
        TransactionLog saved = transactionLogRepository.save(largeAmountLog);

        // Then
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("999999999999999.99"));
    }
}
