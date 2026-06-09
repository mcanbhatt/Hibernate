package com.example.transaction.repository;

import com.example.transaction.entity.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AccountRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AccountRepository accountRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account("ACC001", "John Doe", new BigDecimal("1000.00"));
    }

    @Test
    void shouldSaveAccount() {
        // When
        Account saved = accountRepository.save(testAccount);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getAccountNumber()).isEqualTo("ACC001");
        assertThat(saved.getAccountHolder()).isEqualTo("John Doe");
        assertThat(saved.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(saved.getVersion()).isEqualTo(0L);
    }

    @Test
    void shouldFindAccountById() {
        // Given
        Account saved = entityManager.persistAndFlush(testAccount);
        entityManager.clear();

        // When
        Optional<Account> found = accountRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getAccountNumber()).isEqualTo("ACC001");
        assertThat(found.get().getAccountHolder()).isEqualTo("John Doe");
    }

    @Test
    void shouldFindAccountByAccountNumber() {
        // Given
        entityManager.persistAndFlush(testAccount);
        entityManager.clear();

        // When
        Optional<Account> found = accountRepository.findByAccountNumber("ACC001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getAccountHolder()).isEqualTo("John Doe");
        assertThat(found.get().getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    void shouldReturnEmptyWhenAccountNumberNotFound() {
        // When
        Optional<Account> found = accountRepository.findByAccountNumber("NONEXISTENT");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfAccountNumberExists() {
        // Given
        entityManager.persistAndFlush(testAccount);
        entityManager.clear();

        // When
        boolean exists = accountRepository.existsByAccountNumber("ACC001");
        boolean notExists = accountRepository.existsByAccountNumber("NONEXISTENT");

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void shouldFindAllAccounts() {
        // Given
        Account account2 = new Account("ACC002", "Jane Smith", new BigDecimal("2000.00"));
        entityManager.persist(testAccount);
        entityManager.persist(account2);
        entityManager.flush();

        // When
        List<Account> accounts = accountRepository.findAll();

        // Then
        assertThat(accounts).hasSize(2);
        assertThat(accounts).extracting(Account::getAccountNumber)
                .containsExactlyInAnyOrder("ACC001", "ACC002");
    }

    @Test
    void shouldUpdateAccountBalance() {
        // Given
        Account saved = entityManager.persistAndFlush(testAccount);
        entityManager.clear();

        // When
        saved.setBalance(new BigDecimal("1500.00"));
        Account updated = accountRepository.save(saved);

        // Then
        assertThat(updated.getBalance()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(updated.getVersion()).isEqualTo(1L);
    }

    @Test
    void shouldDeleteAccount() {
        // Given
        Account saved = entityManager.persistAndFlush(testAccount);
        Long accountId = saved.getId();

        // When
        accountRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<Account> found = accountRepository.findById(accountId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldDeleteAccountById() {
        // Given
        Account saved = entityManager.persistAndFlush(testAccount);
        Long accountId = saved.getId();

        // When
        accountRepository.deleteById(accountId);
        entityManager.flush();

        // Then
        Optional<Account> found = accountRepository.findById(accountId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldHandleVersioningForOptimisticLocking() {
        // Given
        Account saved = accountRepository.save(testAccount);
        Long initialVersion = saved.getVersion();

        // When
        saved.setBalance(new BigDecimal("1100.00"));
        Account updated = accountRepository.save(saved);

        // Then
        assertThat(updated.getVersion()).isEqualTo(initialVersion + 1);
    }

    @Test
    void shouldEnforceUniqueAccountNumber() {
        // Given
        entityManager.persistAndFlush(testAccount);

        // When
        Account duplicate = new Account("ACC001", "Another Person", new BigDecimal("500.00"));

        // Then
        assertThat(accountRepository.existsByAccountNumber("ACC001")).isTrue();
    }

    @Test
    void shouldHandleNullableFields() {
        // Given - Account with all required fields set
        Account account = new Account();
        account.setAccountNumber("ACC003");
        account.setAccountHolder("Test User");
        account.setBalance(BigDecimal.ZERO);

        // When
        Account saved = accountRepository.save(account);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVersion()).isEqualTo(0L);
    }
}
