package com.example.transaction.controller;

import com.example.transaction.entity.Category;
import com.example.transaction.entity.Product;
import com.example.transaction.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RelationshipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @BeforeEach
    void setUp() {
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        customerRepository.deleteAll();
    }

    // OneToOne Relationship Tests

    @Test
    void shouldCreateCustomerWithAddress() throws Exception {
        mockMvc.perform(post("/api/relationships/one-to-one/customer-address")
                        .param("name", "John Doe")
                        .param("email", "john@example.com")
                        .param("phone", "555-1234")
                        .param("street", "123 Main St")
                        .param("city", "Springfield")
                        .param("state", "IL")
                        .param("zipCode", "62701")
                        .param("country", "USA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("OneToOne"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.customerId").exists())
                .andExpect(jsonPath("$.addressId").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldDemonstrateOneToOne() throws Exception {
        // Create customer first
        var result = mockMvc.perform(post("/api/relationships/one-to-one/customer-address")
                        .param("name", "Jane Smith")
                        .param("email", "jane@example.com")
                        .param("phone", "555-5678")
                        .param("street", "456 Oak Ave")
                        .param("city", "Chicago")
                        .param("state", "IL")
                        .param("zipCode", "60601")
                        .param("country", "USA"))
                .andReturn();

        // Extract customer ID and demonstrate
        String response = result.getResponse().getContentAsString();
        Long customerId = 1L; // Assuming first customer

        mockMvc.perform(get("/api/relationships/one-to-one/demo/" + customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("OneToOne"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldReturnErrorForInvalidCustomerId() throws Exception {
        mockMvc.perform(get("/api/relationships/one-to-one/demo/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    // OneToMany/ManyToOne Relationship Tests

    @Test
    void shouldCreateOrderWithItems() throws Exception {
        // Create products first
        Product product1 = productRepository.save(
                new Product("SKU001", "Product 1", "Description 1", new BigDecimal("50.00"), 100)
        );
        Product product2 = productRepository.save(
                new Product("SKU002", "Product 2", "Description 2", new BigDecimal("30.00"), 50)
        );

        mockMvc.perform(post("/api/relationships/one-to-many/order-items")
                        .param("orderNumber", "ORD001")
                        .param("status", "PENDING")
                        .param("productIds", product1.getId().toString(), product2.getId().toString())
                        .param("quantities", "2", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("OneToMany/ManyToOne"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.orderId").exists())
                .andExpect(jsonPath("$.itemCount").value(2))
                .andExpect(jsonPath("$.totalAmount").exists());
    }

    @Test
    void shouldDemonstrateOneToMany() throws Exception {
        // Create product and order first
        Product product = productRepository.save(
                new Product("SKU003", "Product 3", "Description 3", new BigDecimal("25.00"), 75)
        );

        var result = mockMvc.perform(post("/api/relationships/one-to-many/order-items")
                        .param("orderNumber", "ORD002")
                        .param("status", "PENDING")
                        .param("productIds", product.getId().toString())
                        .param("quantities", "4"))
                .andReturn();

        Long orderId = 1L; // Assuming first order

        mockMvc.perform(get("/api/relationships/one-to-many/demo/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("OneToMany/ManyToOne"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldReturnErrorForInvalidOrderId() throws Exception {
        mockMvc.perform(get("/api/relationships/one-to-many/demo/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    // ManyToMany Relationship Tests

    @Test
    void shouldCreateProductWithCategories() throws Exception {
        // Create categories first
        Category cat1 = categoryRepository.save(new Category("CAT001", "Electronics", "Electronic devices"));
        Category cat2 = categoryRepository.save(new Category("CAT002", "Gadgets", "Tech gadgets"));

        mockMvc.perform(post("/api/relationships/many-to-many/product-categories")
                        .param("sku", "SKU004")
                        .param("name", "Laptop")
                        .param("description", "Gaming laptop")
                        .param("price", "1299.99")
                        .param("stockQuantity", "50")
                        .param("categoryIds", cat1.getId().toString(), cat2.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("ManyToMany"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.productId").exists())
                .andExpect(jsonPath("$.categoryCount").value(2));
    }

    @Test
    void shouldCreateCategoryWithProducts() throws Exception {
        // Create products first
        Product prod1 = productRepository.save(
                new Product("SKU005", "Mouse", "Wireless mouse", new BigDecimal("29.99"), 100)
        );
        Product prod2 = productRepository.save(
                new Product("SKU006", "Keyboard", "Mechanical keyboard", new BigDecimal("89.99"), 75)
        );

        mockMvc.perform(post("/api/relationships/many-to-many/category-products")
                        .param("code", "CAT003")
                        .param("name", "Accessories")
                        .param("description", "Computer accessories")
                        .param("productIds", prod1.getId().toString(), prod2.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("ManyToMany"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.categoryId").exists())
                .andExpect(jsonPath("$.productCount").value(2));
    }

    @Test
    void shouldDemonstrateManyToMany() throws Exception {
        // Create category and product first
        Category category = categoryRepository.save(new Category("CAT004", "Books", "Physical books"));

        var result = mockMvc.perform(post("/api/relationships/many-to-many/product-categories")
                        .param("sku", "SKU007")
                        .param("name", "Spring Boot Guide")
                        .param("description", "Comprehensive guide")
                        .param("price", "49.99")
                        .param("stockQuantity", "100")
                        .param("categoryIds", category.getId().toString()))
                .andReturn();

        Long productId = 1L; // Assuming first product

        mockMvc.perform(get("/api/relationships/many-to-many/demo/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationshipType").value("ManyToMany"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void shouldReturnErrorForInvalidProductId() throws Exception {
        mockMvc.perform(get("/api/relationships/many-to-many/demo/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    // Cascade Operations Tests

    @Test
    void shouldDemonstrateCascadeOperations() throws Exception {
        // Create customer first
        var result = mockMvc.perform(post("/api/relationships/one-to-one/customer-address")
                        .param("name", "Cascade Test")
                        .param("email", "cascade@example.com")
                        .param("phone", "555-7777")
                        .param("street", "777 Cascade St")
                        .param("city", "CascadeCity")
                        .param("state", "CC")
                        .param("zipCode", "77777")
                        .param("country", "USA"))
                .andReturn();

        Long customerId = 1L; // Assuming first customer

        mockMvc.perform(post("/api/relationships/cascade/demo/" + customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feature").value("Cascade Operations"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    // Fetch Strategies Tests

    @Test
    void shouldDemonstrateFetchStrategies() throws Exception {
        // Create product and order first
        Product product = productRepository.save(
                new Product("SKU008", "Product 8", "Description 8", new BigDecimal("45.00"), 70)
        );

        var result = mockMvc.perform(post("/api/relationships/one-to-many/order-items")
                        .param("orderNumber", "ORD003")
                        .param("status", "PENDING")
                        .param("productIds", product.getId().toString())
                        .param("quantities", "1"))
                .andReturn();

        Long orderId = 1L; // Assuming first order

        mockMvc.perform(get("/api/relationships/fetch/demo/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feature").value("Fetch Strategies"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    // Sample Data Tests

    @Test
    void shouldCreateSampleData() throws Exception {
        mockMvc.perform(post("/api/relationships/sample-data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").exists());
    }

    // Info Tests

    @Test
    void shouldGetRelationshipInfo() throws Exception {
        mockMvc.perform(get("/api/relationships/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relationships").exists())
                .andExpect(jsonPath("$.relationships.OneToOne").exists())
                .andExpect(jsonPath("$.relationships['OneToMany/ManyToOne']").exists())
                .andExpect(jsonPath("$.relationships.ManyToMany").exists())
                .andExpect(jsonPath("$.features").isArray());
    }

    // Error Handling Tests

    @Test
    void shouldHandleMissingParametersInCustomerAddress() throws Exception {
        mockMvc.perform(post("/api/relationships/one-to-one/customer-address")
                        .param("name", "John Doe"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleMissingParametersInOrderItems() throws Exception {
        mockMvc.perform(post("/api/relationships/one-to-many/order-items")
                        .param("orderNumber", "ORD999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleMissingParametersInProductCategories() throws Exception {
        mockMvc.perform(post("/api/relationships/many-to-many/product-categories")
                        .param("sku", "SKU999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnErrorForNonexistentProduct() throws Exception {
        mockMvc.perform(post("/api/relationships/one-to-many/order-items")
                        .param("orderNumber", "ORD999")
                        .param("status", "PENDING")
                        .param("productIds", "999")
                        .param("quantities", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void shouldReturnErrorForNonexistentCategory() throws Exception {
        mockMvc.perform(post("/api/relationships/many-to-many/product-categories")
                        .param("sku", "SKU999")
                        .param("name", "Test")
                        .param("description", "Test")
                        .param("price", "10.00")
                        .param("stockQuantity", "10")
                        .param("categoryIds", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }
}
