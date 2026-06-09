package com.example.transaction.controller;

import com.example.transaction.service.TransactionPropagationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/transaction/propagation")
@RequiredArgsConstructor
@Slf4j
public class TransactionPropagationController {

    private final TransactionPropagationService propagationService;

    @PostMapping("/required")
    public ResponseEntity<Map<String, String>> testRequired(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing REQUIRED propagation for account: {}", accountNumber);

        try {
            propagationService.requiredPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("REQUIRED", "SUCCESS",
                "Transaction completed with REQUIRED propagation"));
        } catch (Exception e) {
            log.error("Error in REQUIRED propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("REQUIRED", "ERROR", e.getMessage()));
        }
    }

    @PostMapping("/requires-new")
    public ResponseEntity<Map<String, String>> testRequiresNew(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing REQUIRES_NEW propagation for account: {}", accountNumber);

        try {
            propagationService.requiresNewPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("REQUIRES_NEW", "SUCCESS",
                "Transaction completed with REQUIRES_NEW propagation"));
        } catch (Exception e) {
            log.error("Error in REQUIRES_NEW propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("REQUIRES_NEW", "ERROR", e.getMessage()));
        }
    }

    @PostMapping("/nested")
    public ResponseEntity<Map<String, String>> testNested(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing NESTED propagation for account: {}", accountNumber);

        try {
            propagationService.nestedPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("NESTED", "SUCCESS",
                "Transaction completed with NESTED propagation"));
        } catch (Exception e) {
            log.error("Error in NESTED propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("NESTED", "ERROR", e.getMessage()));
        }
    }

    @PostMapping("/mandatory")
    public ResponseEntity<Map<String, String>> testMandatory(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing MANDATORY propagation for account: {}", accountNumber);

        try {
            propagationService.mandatoryPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("MANDATORY", "SUCCESS",
                "Transaction completed with MANDATORY propagation"));
        } catch (Exception e) {
            log.error("Error in MANDATORY propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("MANDATORY", "ERROR",
                    "MANDATORY requires existing transaction: " + e.getMessage()));
        }
    }

    @PostMapping("/supports")
    public ResponseEntity<Map<String, String>> testSupports(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing SUPPORTS propagation for account: {}", accountNumber);

        try {
            propagationService.supportsPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("SUPPORTS", "SUCCESS",
                "Transaction completed with SUPPORTS propagation"));
        } catch (Exception e) {
            log.error("Error in SUPPORTS propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("SUPPORTS", "ERROR", e.getMessage()));
        }
    }

    @PostMapping("/not-supported")
    public ResponseEntity<Map<String, String>> testNotSupported(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing NOT_SUPPORTED propagation for account: {}", accountNumber);

        try {
            propagationService.notSupportedPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("NOT_SUPPORTED", "SUCCESS",
                "Transaction completed with NOT_SUPPORTED propagation"));
        } catch (Exception e) {
            log.error("Error in NOT_SUPPORTED propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("NOT_SUPPORTED", "ERROR", e.getMessage()));
        }
    }

    @PostMapping("/never")
    public ResponseEntity<Map<String, String>> testNever(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Testing NEVER propagation for account: {}", accountNumber);

        try {
            propagationService.neverPropagation(accountNumber, amount);
            return ResponseEntity.ok(createResponse("NEVER", "SUCCESS",
                "Transaction completed with NEVER propagation"));
        } catch (Exception e) {
            log.error("Error in NEVER propagation", e);
            return ResponseEntity.badRequest()
                .body(createResponse("NEVER", "ERROR",
                    "NEVER throws exception if transaction exists: " + e.getMessage()));
        }
    }

    @PostMapping("/demo/requires-new")
    public ResponseEntity<Map<String, String>> demoRequiresNew(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Demonstrating REQUIRES_NEW with outer transaction for account: {}", accountNumber);

        try {
            propagationService.demonstrateRequiresNew(accountNumber, amount);
            return ResponseEntity.ok(createResponse("DEMO_REQUIRES_NEW", "SUCCESS",
                "Demonstrated REQUIRES_NEW: inner transaction ran independently"));
        } catch (Exception e) {
            log.error("Error in REQUIRES_NEW demo", e);
            return ResponseEntity.badRequest()
                .body(createResponse("DEMO_REQUIRES_NEW", "ERROR", e.getMessage()));
        }
    }

    @PostMapping("/demo/nested")
    public ResponseEntity<Map<String, String>> demoNested(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        log.info("Demonstrating NESTED with outer transaction for account: {}", accountNumber);

        try {
            propagationService.demonstrateNested(accountNumber, amount);
            return ResponseEntity.ok(createResponse("DEMO_NESTED", "SUCCESS",
                "Demonstrated NESTED: inner transaction can roll back independently"));
        } catch (Exception e) {
            log.error("Error in NESTED demo", e);
            return ResponseEntity.badRequest()
                .body(createResponse("DEMO_NESTED", "ERROR", e.getMessage()));
        }
    }

    private Map<String, String> createResponse(String propagationType, String status, String message) {
        Map<String, String> response = new HashMap<>();
        response.put("propagationType", propagationType);
        response.put("status", status);
        response.put("message", message);
        return response;
    }
}
