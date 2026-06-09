package com.example.transaction.service;

import com.example.transaction.entity.Account;
import com.example.transaction.entity.TransactionLog;
import com.example.transaction.repository.AccountRepository;
import com.example.transaction.repository.TransactionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionPropagationService {

    private final AccountRepository accountRepository;
    private final TransactionLogRepository transactionLogRepository;

    // REQUIRED: Use existing transaction or create a new one (DEFAULT)
    @Transactional(propagation = Propagation.REQUIRED)
    public void requiredPropagation(String accountNumber, BigDecimal amount) {
        log.info("REQUIRED propagation - Using existing or creating new transaction");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        logTransaction(accountNumber, "CREDIT", amount, "SUCCESS", "REQUIRED propagation demo");
    }

    // REQUIRES_NEW: Always create a new transaction, suspend the current one
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void requiresNewPropagation(String accountNumber, BigDecimal amount) {
        log.info("REQUIRES_NEW propagation - Creating new transaction, suspending current");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        TransactionLog txLog = new TransactionLog(accountNumber, "CREDIT", amount, "SUCCESS", "REQUIRES_NEW propagation demo");
        transactionLogRepository.save(txLog);
    }

    // NESTED: Execute within a nested transaction if current transaction exists
    @Transactional(propagation = Propagation.NESTED)
    public void nestedPropagation(String accountNumber, BigDecimal amount) {
        log.info("NESTED propagation - Creating nested transaction");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        TransactionLog txLog = new TransactionLog(accountNumber, "DEBIT", amount, "SUCCESS", "NESTED propagation demo");
        transactionLogRepository.save(txLog);
    }

    // MANDATORY: Must execute within an existing transaction, throw exception if none exists
    @Transactional(propagation = Propagation.MANDATORY)
    public void mandatoryPropagation(String accountNumber, BigDecimal amount) {
        log.info("MANDATORY propagation - Must have existing transaction");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        TransactionLog txLog = new TransactionLog(accountNumber, "CREDIT", amount, "SUCCESS", "MANDATORY propagation demo");
        transactionLogRepository.save(txLog);
    }

    // SUPPORTS: Execute within transaction if one exists, otherwise execute non-transactionally
    @Transactional(propagation = Propagation.SUPPORTS)
    public void supportsPropagation(String accountNumber, BigDecimal amount) {
        log.info("SUPPORTS propagation - Use transaction if exists, otherwise non-transactional");
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        TransactionLog txLog = new TransactionLog(accountNumber, "CREDIT", amount, "SUCCESS", "SUPPORTS propagation demo");
        transactionLogRepository.save(txLog);
    }

    // NOT_SUPPORTED: Execute non-transactionally, suspend current transaction if exists
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void notSupportedPropagation(String accountNumber, BigDecimal amount) {
        log.info("NOT_SUPPORTED propagation - Execute non-transactionally, suspend current");
        TransactionLog txLog = new TransactionLog(accountNumber, "INFO", amount, "SUCCESS", "NOT_SUPPORTED propagation demo");
        transactionLogRepository.save(txLog);
    }

    // NEVER: Execute non-transactionally, throw exception if transaction exists
    @Transactional(propagation = Propagation.NEVER)
    public void neverPropagation(String accountNumber, BigDecimal amount) {
        log.info("NEVER propagation - Must not have existing transaction");
        TransactionLog txLog = new TransactionLog(accountNumber, "INFO", amount, "SUCCESS", "NEVER propagation demo");
        transactionLogRepository.save(txLog);
    }

    // Helper method to log transactions
    private void logTransaction(String accountNumber, String type, BigDecimal amount, String status, String description) {
        TransactionLog txLog = new TransactionLog(accountNumber, type, amount, status, description);
        transactionLogRepository.save(txLog);
    }

    // Demo methods that combine different propagations
    @Transactional
    public void demonstrateRequiresNew(String accountNumber, BigDecimal amount) {
        log.info("Starting outer transaction");
        requiredPropagation(accountNumber, amount);

        // This will run in a separate transaction
        requiresNewPropagation(accountNumber, amount);

        log.info("Outer transaction continues");
    }

    @Transactional
    public void demonstrateNested(String accountNumber, BigDecimal amount) {
        log.info("Starting outer transaction");
        requiredPropagation(accountNumber, amount);

        try {
            // This will run in a nested transaction
            nestedPropagation(accountNumber, amount);
        } catch (Exception e) {
            log.error("Nested transaction failed, but outer can continue");
        }

        log.info("Outer transaction continues");
    }
}
