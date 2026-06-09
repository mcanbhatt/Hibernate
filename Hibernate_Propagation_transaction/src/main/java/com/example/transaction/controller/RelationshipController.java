package com.example.transaction.controller;

import com.example.transaction.entity.*;
import com.example.transaction.service.RelationshipDemoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/relationships")
@RequiredArgsConstructor
@Slf4j
public class RelationshipController {

    private final RelationshipDemoService relationshipService;

    // OneToOne Relationship Endpoints
    @PostMapping("/one-to-one/customer-address")
    public ResponseEntity<Map<String, Object>> createCustomerWithAddress(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String street,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String zipCode,
            @RequestParam String country) {

        log.info("Creating customer with address - OneToOne relationship");

        try {
            Customer customer = relationshipService.createCustomerWithAddress(
                name, email, phone, street, city, state, zipCode, country);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "OneToOne");
            response.put("status", "SUCCESS");
            response.put("customerId", customer.getId());
            response.put("addressId", customer.getAddress().getId());
            response.put("message", "Customer and Address created with bidirectional OneToOne relationship");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating customer with address", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("OneToOne", e.getMessage()));
        }
    }

    @GetMapping("/one-to-one/demo/{customerId}")
    public ResponseEntity<Map<String, Object>> demonstrateOneToOne(@PathVariable Long customerId) {
        log.info("Demonstrating OneToOne relationship for customer: {}", customerId);

        try {
            relationshipService.demonstrateOneToOne(customerId);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "OneToOne");
            response.put("status", "SUCCESS");
            response.put("message", "OneToOne relationship demonstrated - check logs for details");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error demonstrating OneToOne", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("OneToOne", e.getMessage()));
        }
    }

    // OneToMany/ManyToOne Relationship Endpoints
    @PostMapping("/one-to-many/order-items")
    public ResponseEntity<Map<String, Object>> createOrderWithItems(
            @RequestParam String orderNumber,
            @RequestParam String status,
            @RequestParam List<Long> productIds,
            @RequestParam List<Integer> quantities) {

        log.info("Creating order with items - OneToMany/ManyToOne relationship");

        try {
            Order order = relationshipService.createOrderWithItems(
                orderNumber, status, productIds, quantities);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "OneToMany/ManyToOne");
            response.put("status", "SUCCESS");
            response.put("orderId", order.getId());
            response.put("itemCount", order.getOrderItems().size());
            response.put("totalAmount", order.getTotalAmount());
            response.put("message", "Order and OrderItems created with bidirectional OneToMany/ManyToOne relationship");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating order with items", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("OneToMany/ManyToOne", e.getMessage()));
        }
    }

    @GetMapping("/one-to-many/demo/{orderId}")
    public ResponseEntity<Map<String, Object>> demonstrateOneToMany(@PathVariable Long orderId) {
        log.info("Demonstrating OneToMany/ManyToOne relationship for order: {}", orderId);

        try {
            relationshipService.demonstrateOneToMany(orderId);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "OneToMany/ManyToOne");
            response.put("status", "SUCCESS");
            response.put("message", "OneToMany/ManyToOne relationship demonstrated - check logs for details");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error demonstrating OneToMany", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("OneToMany/ManyToOne", e.getMessage()));
        }
    }

    // ManyToMany Relationship Endpoints
    @PostMapping("/many-to-many/product-categories")
    public ResponseEntity<Map<String, Object>> createProductWithCategories(
            @RequestParam String sku,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal price,
            @RequestParam Integer stockQuantity,
            @RequestParam List<Long> categoryIds) {

        log.info("Creating product with categories - ManyToMany relationship");

        try {
            Product product = relationshipService.createProductWithCategories(
                sku, name, description, price, stockQuantity, categoryIds);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "ManyToMany");
            response.put("status", "SUCCESS");
            response.put("productId", product.getId());
            response.put("categoryCount", product.getCategories().size());
            response.put("message", "Product created with bidirectional ManyToMany relationship to Categories");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating product with categories", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("ManyToMany", e.getMessage()));
        }
    }

    @PostMapping("/many-to-many/category-products")
    public ResponseEntity<Map<String, Object>> createCategoryWithProducts(
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam List<Long> productIds) {

        log.info("Creating category with products - ManyToMany relationship (inverse)");

        try {
            Category category = relationshipService.createCategoryWithProducts(
                code, name, description, productIds);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "ManyToMany");
            response.put("status", "SUCCESS");
            response.put("categoryId", category.getId());
            response.put("productCount", category.getProducts().size());
            response.put("message", "Category created with bidirectional ManyToMany relationship to Products");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating category with products", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("ManyToMany", e.getMessage()));
        }
    }

    @GetMapping("/many-to-many/demo/{productId}")
    public ResponseEntity<Map<String, Object>> demonstrateManyToMany(@PathVariable Long productId) {
        log.info("Demonstrating ManyToMany relationship for product: {}", productId);

        try {
            relationshipService.demonstrateManyToMany(productId);

            Map<String, Object> response = new HashMap<>();
            response.put("relationshipType", "ManyToMany");
            response.put("status", "SUCCESS");
            response.put("message", "ManyToMany relationship demonstrated - check logs for details");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error demonstrating ManyToMany", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("ManyToMany", e.getMessage()));
        }
    }

    // Cascade Operations Demo
    @PostMapping("/cascade/demo/{customerId}")
    public ResponseEntity<Map<String, Object>> demonstrateCascadeOperations(
            @PathVariable Long customerId) {

        log.info("Demonstrating cascade operations for customer: {}", customerId);

        try {
            relationshipService.demonstrateCascadeOperations(customerId);

            Map<String, Object> response = new HashMap<>();
            response.put("feature", "Cascade Operations");
            response.put("status", "SUCCESS");
            response.put("message", "Cascade operations demonstrated - check logs for details");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error demonstrating cascade operations", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("Cascade Operations", e.getMessage()));
        }
    }

    // Fetch Strategies Demo
    @GetMapping("/fetch/demo/{orderId}")
    public ResponseEntity<Map<String, Object>> demonstrateFetchStrategies(@PathVariable Long orderId) {
        log.info("Demonstrating fetch strategies for order: {}", orderId);

        try {
            relationshipService.demonstrateFetchStrategies(orderId);

            Map<String, Object> response = new HashMap<>();
            response.put("feature", "Fetch Strategies");
            response.put("status", "SUCCESS");
            response.put("message", "Fetch strategies demonstrated - check logs for details");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error demonstrating fetch strategies", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("Fetch Strategies", e.getMessage()));
        }
    }

    // Sample Data Creation
    @PostMapping("/sample-data")
    public ResponseEntity<Map<String, Object>> createSampleData() {
        log.info("Creating sample data for relationship demonstrations");

        try {
            relationshipService.createSampleData();

            Map<String, Object> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Sample data created - Categories, Products, and Customer with Address");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating sample data", e);
            return ResponseEntity.badRequest()
                .body(createErrorResponse("Sample Data", e.getMessage()));
        }
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getRelationshipInfo() {
        Map<String, Object> info = new HashMap<>();

        Map<String, String> relationships = new HashMap<>();
        relationships.put("OneToOne", "Customer <-> Address (bidirectional with cascade)");
        relationships.put("OneToMany/ManyToOne", "Order <-> OrderItems (bidirectional with cascade)");
        relationships.put("ManyToMany", "Product <-> Category (bidirectional)");

        info.put("relationships", relationships);
        info.put("features", List.of(
            "Bidirectional relationships with helper methods",
            "Cascade operations (ALL, PERSIST, MERGE)",
            "Fetch strategies (LAZY, EAGER)",
            "Orphan removal",
            "Join tables for ManyToMany"
        ));

        return ResponseEntity.ok(info);
    }

    private Map<String, Object> createErrorResponse(String feature, String errorMessage) {
        Map<String, Object> response = new HashMap<>();
        response.put("feature", feature);
        response.put("status", "ERROR");
        response.put("message", errorMessage);
        return response;
    }
}
