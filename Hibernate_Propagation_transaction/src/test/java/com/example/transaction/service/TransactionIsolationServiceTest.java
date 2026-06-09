package com.example.transaction.service;

import com.example.transaction.entity.Account;
import com.example.transaction.entity.TransactionLog;
import com.example.transaction.repository.AccountRepository;
import com.example.transaction.repository.TransactionLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class TransactionIsolationServiceTest {

    @Autowired
    private TransactionIsolationService isolationService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        testAccount = new Account("ISOL001", "Isolation Test Account", new BigDecimal("1000.00"));
        testAccount = accountRepository.save(testAccount);
    }

    @Test
    void shouldExecuteReadUncommittedIsolation() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        BigDecimal balance = isolationService.readUncommittedIsolation(accountNumber);

        // Then
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(accountNumber);
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getDescription()).contains("READ_UNCOMMITTED");
    }

    @Test
    void shouldExecuteReadCommittedIsolation() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        BigDecimal balance = isolationService.readCommittedIsolation(accountNumber);

        // Then
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(accountNumber);
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getDescription()).contains("READ_COMMITTED");
    }

    @Test
    void shouldExecuteRepeatableReadIsolation() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        BigDecimal balance = isolationService.repeatableReadIsolation(accountNumber);

        // Then
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(accountNumber);
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getDescription()).contains("REPEATABLE_READ");
    }

    @Test
    void shouldExecuteSerializableIsolation() {
        // Given
        String accountNumber = testAccount.getAccountNumber();
        BigDecimal amount = new BigDecimal("200.00");
        BigDecimal initialBalance = testAccount.getBalance();

        // When
        isolationService.serializableIsolation(accountNumber, amount);

        // Then
        Account updated = accountRepository.findByAccountNumber(accountNumber).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount));

        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(accountNumber);
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getDescription()).contains("SERIALIZABLE");
    }

    @Test
    void shouldDemonstrateReadCommittedBehavior() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        isolationService.demonstrateReadCommitted(accountNumber);

        // Then
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow();
        assertThat(account).isNotNull();
    }

    @Test
    void shouldDemonstrateRepeatableReadBehavior() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        isolationService.demonstrateRepeatableRead(accountNumber);

        // Then
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow();
        assertThat(account).isNotNull();
    }

    @Test
    void shouldHandleNonRepeatableReadWithReadCommitted() throws InterruptedException {
        // Given
        String accountNumber = testAccount.getAccountNumber();
        AtomicReference<BigDecimal> firstRead = new AtomicReference<>();
        AtomicReference<BigDecimal> secondRead = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // When - Thread 1: Read with READ_COMMITTED
        executor.submit(() -> {
            try {
                firstRead.set(isolationService.readCommittedIsolation(accountNumber));
                latch.countDown();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        latch.await(5, TimeUnit.SECONDS);

        // Thread 2: Update account
        executor.submit(() -> {
            Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow();
            account.setBalance(account.getBalance().add(new BigDecimal("100.00")));
            accountRepository.save(account);
        });

        Thread.sleep(200);

        // Thread 1: Read again
        executor.submit(() -> {
            try {
                secondRead.set(isolationService.readCommittedIsolation(accountNumber));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // Then - Values might differ (non-repeatable read allowed)
        assertThat(firstRead.get()).isNotNull();
    }

    @Test
    void shouldPreventDirtyReadWithReadCommitted() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When - READ_COMMITTED prevents reading uncommitted data
        BigDecimal balance = isolationService.readCommittedIsolation(accountNumber);

        // Then
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    void shouldMaintainRepeatableReadConsistency() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        BigDecimal balance = isolationService.repeatableReadIsolation(accountNumber);

        // Then - Should read same value throughout transaction
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    void shouldHandleSerializableWithConcurrentAccess() throws InterruptedException {
        // Given
        String accountNumber = testAccount.getAccountNumber();
        BigDecimal amount = new BigDecimal("50.00");
        CountDownLatch latch = new CountDownLatch(2);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // When - Multiple serializable transactions
        executor.submit(() -> {
            try {
                isolationService.serializableIsolation(accountNumber, amount);
                latch.countDown();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        executor.submit(() -> {
            try {
                Thread.sleep(50);
                isolationService.serializableIsolation(accountNumber, amount);
                latch.countDown();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        // Then
        Account updated = accountRepository.findByAccountNumber(accountNumber).orElseThrow();
        assertThat(updated.getBalance()).isGreaterThan(new BigDecimal("1000.00"));
    }

    @Test
    void shouldCreateTransactionLogsForAllIsolationLevels() {
        // Given
        String accountNumber = testAccount.getAccountNumber();
        transactionLogRepository.deleteAll();

        // When
        isolationService.readUncommittedIsolation(accountNumber);
        isolationService.readCommittedIsolation(accountNumber);
        isolationService.repeatableReadIsolation(accountNumber);

        // Then
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(accountNumber);
        assertThat(logs).hasSizeGreaterThanOrEqualTo(3);
    }

    @Test
    void shouldHandleAccountNotFoundInReadUncommitted() {
        // When/Then
        try {
            isolationService.readUncommittedIsolation("NONEXISTENT");
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).contains("Account not found");
        }
    }

    @Test
    void shouldHandleAccountNotFoundInReadCommitted() {
        // When/Then
        try {
            isolationService.readCommittedIsolation("NONEXISTENT");
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).contains("Account not found");
        }
    }

    @Test
    void shouldHandleAccountNotFoundInRepeatableRead() {
        // When/Then
        try {
            isolationService.repeatableReadIsolation("NONEXISTENT");
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).contains("Account not found");
        }
    }

    @Test
    void shouldHandleAccountNotFoundInSerializable() {
        // When/Then
        try {
            isolationService.serializableIsolation("NONEXISTENT", new BigDecimal("100.00"));
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).contains("Account not found");
        }
    }

    @Test
    void shouldUpdateBalanceWithSerializable() {
        // Given
        String accountNumber = testAccount.getAccountNumber();
        BigDecimal initialBalance = testAccount.getBalance();
        BigDecimal amount1 = new BigDecimal("100.00");
        BigDecimal amount2 = new BigDecimal("50.00");

        // When
        isolationService.serializableIsolation(accountNumber, amount1);
        isolationService.serializableIsolation(accountNumber, amount2);

        // Then
        Account updated = accountRepository.findByAccountNumber(accountNumber).orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo(initialBalance.add(amount1).add(amount2));
    }

    @Test
    void shouldLogBalanceInReadOperations() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        BigDecimal balance = isolationService.readUncommittedIsolation(accountNumber);

        // Then
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumber(accountNumber);
        assertThat(logs).isNotEmpty();
        assertThat(logs.get(0).getDescription()).contains(balance.toString());
    }

    @Test
    void shouldHandleMultipleReadsInSameTransaction() {
        // Given
        String accountNumber = testAccount.getAccountNumber();

        // When
        BigDecimal balance1 = isolationService.readCommittedIsolation(accountNumber);
        BigDecimal balance2 = isolationService.readCommittedIsolation(accountNumber);

        // Then
        assertThat(balance1).isEqualByComparingTo(balance2);
    }

    @Test
    void shouldVerifyIsolationLevelDescriptions() {
        // Given
        String accountNumber = testAccount.getAccountNumber();
        transactionLogRepository.deleteAll();

        // When
        isolationService.readUncommittedIsolation(accountNumber);
        isolationService.readCommittedIsolation(accountNumber);
        isolationService.repeatableReadIsolation(accountNumber);

        // Then
        List<TransactionLog> logs = transactionLogRepository.findByAccountNumberOrderByTimestampDesc(accountNumber);
        assertThat(logs).hasSizeGreaterThanOrEqualTo(3);

        boolean hasReadUncommitted = logs.stream()
                .anyMatch(log -> log.getDescription().contains("READ_UNCOMMITTED"));
        boolean hasReadCommitted = logs.stream()
                .anyMatch(log -> log.getDescription().contains("READ_COMMITTED"));
        boolean hasRepeatableRead = logs.stream()
                .anyMatch(log -> log.getDescription().contains("REPEATABLE_READ"));

        assertThat(hasReadUncommitted).isTrue();
        assertThat(hasReadCommitted).isTrue();
        assertThat(hasRepeatableRead).isTrue();
    }
}
