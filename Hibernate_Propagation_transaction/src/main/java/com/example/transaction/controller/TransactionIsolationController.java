package com.example.transaction.controller;

import com.example.transaction.service.TransactionIsolationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/transaction/isolation")
@RequiredArgsConstructor
@Slf4j
public class TransactionIsolationController {

    private final TransactionIsolationService isolationService;

    @GetMapping("/read-uncommitted")
    public ResponseEntity<Map<String, Object>> testReadUncommitted(
            @RequestParam String accountNumber) {
        log.info("Testing READ_UNCOMMITTED isolation for account: {}", accountNumber);

        try {
            BigDecimal balance = isolationService.readUncommittedIsolation(accountNumber);
            return ResponseEntity.ok(createResponse("READ_UNCOMMITTED", "SUCCESS",
                "Read completed with READ_UNCOMMITTED isolation", balance));
        } catch (Exception e) {
            log.error("Error in READ_UNCOMMITTED isolation", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("READ_UNCOMMITTED", e.getMessage()));
        }
    }

    @GetMapping("/read-committed")
    public ResponseEntity<Map<String, Object>> testReadCommitted(
            @RequestParam String accountNumber) {
        log.info("Testing READ_COMMITTED isolation for account: {}", accountNumber);

        try {
            BigDecimal balance = isolationService.readCommittedIsolation(accountNumber);
            return ResponseEntity.ok(createResponse("READ_COMMITTED", "SUCCESS",
                "Read completed with READ_COMMITTED isolation", balance));
        } catch (Exception e) {
            log.error("Error in READ_COMMITTED isolation", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("READ_COMMITTED", e.getMessage()));
        }
    }

    @GetMapping("/repeatable-read")
    public ResponseEntity<Map<String, Object>> testRepeatableRead(
            @RequestParam String accountNumber) {
        log.info("Testing REPEATABLE_READ isolation for account: {}", accountNumber);

        try {
            BigDecimal balance = isolationService.repeatableReadIsolation(accountNumber);
            return ResponseEntity.ok(createResponse("REPEATABLE_READ", "SUCCESS",
                "Read completed with REPEATABLE_READ isolation", balance));
        } catch (Exception e) {
            log.error("Error in REPEATABLE_READ isolation", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("REPEATABLE_READ", e.getMessage()));
        }
    }

    @PostMapping("/serializable")
    public ResponseEntity<Map<String, Object>> testSerializable(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing SERIALIZABLE isolation for account: {}", accountNumber);

        try {
            isolationService.serializableIsolation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("SERIALIZABLE", "SUCCESS",
                "Transaction completed with SERIALIZABLE isolation", amount));
        } catch (Exception e) {
            log.error("Error in SERIALIZABLE isolation", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("SERIALIZABLE", e.getMessage()));
        }
    }

    @GetMapping("/demo/read-committed")
    public ResponseEntity<Map<String, Object>> demoReadCommitted(
            @RequestParam String accountNumber) {
        log.info("Demonstrating READ_COMMITTED isolation behavior for account: {}", accountNumber);

        try {
            isolationService.demonstrateReadCommitted(accountNumber);
            return ResponseEntity.ok(createResponse("DEMO_READ_COMMITTED", "SUCCESS",
                "Demonstrated READ_COMMITTED: allows non-repeatable reads", null));
        } catch (Exception e) {
            log.error("Error in READ_COMMITTED demo", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("DEMO_READ_COMMITTED", e.getMessage()));
        }
    }

    @GetMapping("/demo/repeatable-read")
    public ResponseEntity<Map<String, Object>> demoRepeatableRead(
            @RequestParam String accountNumber) {
        log.info("Demonstrating REPEATABLE_READ isolation behavior for account: {}", accountNumber);

        try {
            isolationService.demonstrateRepeatableRead(accountNumber);
            return ResponseEntity.ok(createResponse("DEMO_REPEATABLE_READ", "SUCCESS",
                "Demonstrated REPEATABLE_READ: prevents non-repeatable reads", null));
        } catch (Exception e) {
            log.error("Error in REPEATABLE_READ demo", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("DEMO_REPEATABLE_READ", e.getMessage()));
        }
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getIsolationLevelsInfo() {
        Map<String, Object> info = new HashMap<>();

        Map<String, String> levels = new HashMap<>();
        levels.put("READ_UNCOMMITTED", "Lowest isolation - allows dirty reads, non-repeatable reads, and phantom reads");
        levels.put("READ_COMMITTED", "Prevents dirty reads - allows non-repeatable reads and phantom reads");
        levels.put("REPEATABLE_READ", "Prevents dirty and non-repeatable reads - allows phantom reads");
        levels.put("SERIALIZABLE", "Highest isolation - prevents all anomalies (dirty reads, non-repeatable reads, phantom reads)");

        info.put("isolationLevels", levels);
        info.put("description", "Transaction isolation levels in order of increasing isolation");

        return ResponseEntity.ok(info);
    }

    private Map<String, Object> createResponse(String isolationType, String status,
                                               String message, BigDecimal balance) {
        Map<String, Object> response = new HashMap<>();
        response.put("isolationType", isolationType);
        response.put("status", status);
        response.put("message", message);
        if (balance != null) {
            response.put("balance", balance);
        }
        return response;
    }

    private Map<String, Object> createErrorResponse(String isolationType, String errorMessage) {
        Map<String, Object> response = new HashMap<>();
        response.put("isolationType", isolationType);
        response.put("status", "ERROR");
        response.put("message", errorMessage);
        return response;
    }
}
