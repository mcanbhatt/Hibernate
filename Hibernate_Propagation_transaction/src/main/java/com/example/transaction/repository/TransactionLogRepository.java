package com.example.transaction.repository;

import com.example.transaction.entity.TransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionLogRepository extends JpaRepository<TransactionLog, Long> {

    List<TransactionLog> findByAccountNumber(String accountNumber);

    List<TransactionLog> findByAccountNumberOrderByTimestampDesc(String accountNumber);
}
