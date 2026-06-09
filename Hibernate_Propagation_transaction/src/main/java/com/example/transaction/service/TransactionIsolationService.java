package com.example.transaction.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.example.transaction.entity.Account;
import com.example.transaction.entity.TransactionLog;
import com.example.transaction.repository.AccountRepository;
import com.example.transaction.repository.TransactionLogRepository;

import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionIsolationService {

    private final AccountRepository accountRepository;
    private final TransactionLogRepository transactionLogRepository;

    // READ_UNCOMMITTED: Lowest isolation level, allows dirty reads
    // Can read uncommitted changes from other transactions
    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public BigDecimal readUncommittedIsolation(String accountNumber) {
        log.info("READ_UNCOMMITTED isolation - Can read uncommitted data (dirty reads)");

        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber);
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            BigDecimal balance = account.getBalance();

            TransactionLog txLog = new TransactionLog(
                accountNumber, "READ", BigDecimal.ZERO, "SUCCESS",
                "READ_UNCOMMITTED: Balance read = " + balance
            );
            transactionLogRepository.save(txLog);

            return balance;
        }

        throw new RuntimeException("Account not found");
    }

    // READ_COMMITTED: Prevents dirty reads, but allows non-repeatable reads
    // Only reads committed data
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BigDecimal readCommittedIsolation(String accountNumber) {
        log.info("READ_COMMITTED isolation - Prevents dirty reads, allows non-repeatable reads");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal balance = account.getBalance();

        TransactionLog txLog = new TransactionLog(
            accountNumber, "READ", BigDecimal.ZERO, "SUCCESS",
            "READ_COMMITTED: Balance read = " + balance
        );
        transactionLogRepository.save(txLog);

        // Simulate some processing time
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Re-read account - might get different value (non-repeatable read)
        Account accountAgain = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        BigDecimal balanceAgain = accountAgain.getBalance();

        log.info("First read: {}, Second read: {}", balance, balanceAgain);

        return balanceAgain;
    }

    // REPEATABLE_READ: Prevents dirty reads and non-repeatable reads
    // Same query returns same results throughout transaction
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public BigDecimal repeatableReadIsolation(String accountNumber) {
        log.info("REPEATABLE_READ isolation - Prevents dirty and non-repeatable reads");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal balance = account.getBalance();

        TransactionLog txLog = new TransactionLog(
            accountNumber, "READ", BigDecimal.ZERO, "SUCCESS",
            "REPEATABLE_READ: First balance read = " + balance
        );
        transactionLogRepository.save(txLog);

        // Simulate some processing time
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Re-read account - should get same value (repeatable read)
        Account accountAgain = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        BigDecimal balanceAgain = accountAgain.getBalance();

        log.info("First read: {}, Second read: {} (should be same)", balance, balanceAgain);

        return balanceAgain;
    }

    // SERIALIZABLE: Highest isolation level, prevents all anomalies
    // Transactions execute as if they are serialized
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void serializableIsolation(String accountNumber, BigDecimal amount) {
        log.info("SERIALIZABLE isolation - Highest isolation, prevents all anomalies");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal oldBalance = account.getBalance();
        BigDecimal newBalance = oldBalance.add(amount);

        account.setBalance(newBalance);
        accountRepository.save(account);

        TransactionLog txLog = new TransactionLog(
            accountNumber, "CREDIT", amount, "SUCCESS",
            "SERIALIZABLE: Balance updated from " + oldBalance + " to " + newBalance
        );
        transactionLogRepository.save(txLog);

        log.info("Account {} balance updated: {} -> {}", accountNumber, oldBalance, newBalance);
    }

    // Demonstrate isolation level differences with concurrent access simulation
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void demonstrateReadCommitted(String accountNumber) {
        log.info("=== Demonstrating READ_COMMITTED ===");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        log.info("Initial read - Balance: {}", account.getBalance());

        // Another transaction could modify this account here
        // We would see the new value on next read (non-repeatable read allowed)

        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Account accountReread = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        log.info("Second read - Balance: {} (might differ from first read)", accountReread.getBalance());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void demonstrateRepeatableRead(String accountNumber) {
        log.info("=== Demonstrating REPEATABLE_READ ===");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        log.info("Initial read - Balance: {}", account.getBalance());

        // Another transaction could modify this account here
        // But we will see the same value on next read (repeatable read guaranteed)

        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Account accountReread = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        log.info("Second read - Balance: {} (should be same as first read)", accountReread.getBalance());
    }
}
