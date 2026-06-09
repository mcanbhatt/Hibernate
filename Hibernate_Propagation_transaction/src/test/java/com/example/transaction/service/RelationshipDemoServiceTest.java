package com.example.transaction.service;

import com.example.transaction.entity.*;
import com.example.transaction.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class RelationshipDemoServiceTest {

    @Autowired
    private RelationshipDemoService relationshipService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        addressRepository.deleteAll();
        customerRepository.deleteAll();
    }

    // OneToOne Relationship Tests

    @Test
    void shouldCreateCustomerWithAddress() {
        // When
        Customer customer = relationshipService.createCustomerWithAddress(
                "John Doe", "john@example.com", "555-1234",
                "123 Main St", "Springfield", "IL", "62701", "USA"
        );

        // Then
        assertThat(customer).isNotNull();
        assertThat(customer.getId()).isNotNull();
        assertThat(customer.getAddress()).isNotNull();
        assertThat(customer.getAddress().getStreet()).isEqualTo("123 Main St");
        assertThat(customer.getAddress().getCustomer()).isEqualTo(customer);
    }

    @Test
    void shouldDemonstrateOneToOne() {
        // Given
        Customer customer = relationshipService.createCustomerWithAddress(
                "Jane Smith", "jane@example.com", "555-5678",
                "456 Oak Ave", "Chicago", "IL", "60601", "USA"
        );

        // When/Then - Should not throw exception
        relationshipService.demonstrateOneToOne(customer.getId());
    }

    @Test
    void shouldMaintainBidirectionalOneToOne() {
        // Given
        Customer customer = relationshipService.createCustomerWithAddress(
                "Test User", "test@example.com", "555-0000",
                "789 Elm St", "Boston", "MA", "02101", "USA"
        );

        // When
        Customer found = customerRepository.findById(customer.getId()).orElseThrow();

        // Then
        assertThat(found.getAddress()).isNotNull();
        assertThat(found.getAddress().getCustomer()).isEqualTo(found);
    }

    @Test
    void shouldCascadeDeleteAddress() {
        // Given
        Customer customer = relationshipService.createCustomerWithAddress(
                "Delete Test", "delete@example.com", "555-9999",
                "999 Delete St", "TestCity", "TX", "99999", "USA"
        );
        Long addressId = customer.getAddress().getId();

        // When
        customerRepository.delete(customer);

        // Then
        assertThat(addressRepository.findById(addressId)).isEmpty();
    }

    // OneToMany/ManyToOne Relationship Tests

    @Test
    void shouldCreateOrderWithItems() {
        // Given
        Product product1 = productRepository.save(
                new Product("SKU001", "Product 1", "Desc 1", new BigDecimal("50.00"), 100)
        );
        Product product2 = productRepository.save(
                new Product("SKU002", "Product 2", "Desc 2", new BigDecimal("30.00"), 50)
        );

        // When
        Order order = relationshipService.createOrderWithItems(
                "ORD001", "PENDING",
                Arrays.asList(product1.getId(), product2.getId()),
                Arrays.asList(2, 3)
        );

        // Then
        assertThat(order).isNotNull();
        assertThat(order.getOrderItems()).hasSize(2);
        assertThat(order.getTotalAmount()).isEqualByComparingTo(new BigDecimal("190.00"));
    }

    @Test
    void shouldDemonstrateOneToMany() {
        // Given
        Product product = productRepository.save(
                new Product("SKU003", "Product 3", "Desc 3", new BigDecimal("25.00"), 75)
        );
        Order order = relationshipService.createOrderWithItems(
                "ORD002", "PENDING",
                Arrays.asList(product.getId()),
                Arrays.asList(4)
        );

        // When/Then - Should not throw exception
        relationshipService.demonstrateOneToMany(order.getId());
    }

    @Test
    void shouldMaintainBidirectionalOneToMany() {
        // Given
        Product product = productRepository.save(
                new Product("SKU004", "Product 4", "Desc 4", new BigDecimal("40.00"), 60)
        );
        Order order = relationshipService.createOrderWithItems(
                "ORD003", "PENDING",
                Arrays.asList(product.getId()),
                Arrays.asList(1)
        );

        // When
        Order found = orderRepository.findById(order.getId()).orElseThrow();

        // Then
        assertThat(found.getOrderItems()).isNotEmpty();
        assertThat(found.getOrderItems().get(0).getOrder()).isEqualTo(found);
    }

    @Test
    void shouldCascadeDeleteOrderItems() {
        // Given
        Product product = productRepository.save(
                new Product("SKU005", "Product 5", "Desc 5", new BigDecimal("35.00"), 80)
        );
        Order order = relationshipService.createOrderWithItems(
                "ORD004", "PENDING",
                Arrays.asList(product.getId()),
                Arrays.asList(2)
        );
        Long itemId = order.getOrderItems().get(0).getId();

        // When
        orderRepository.delete(order);

        // Then
        assertThat(orderItemRepository.findById(itemId)).isEmpty();
    }

    @Test
    void shouldCalculateOrderTotalCorrectly() {
        // Given
        Product product1 = productRepository.save(
                new Product("SKU006", "Product 6", "Desc 6", new BigDecimal("20.00"), 100)
        );
        Product product2 = productRepository.save(
                new Product("SKU007", "Product 7", "Desc 7", new BigDecimal("15.00"), 50)
        );

        // When
        Order order = relationshipService.createOrderWithItems(
                "ORD005", "PENDING",
                Arrays.asList(product1.getId(), product2.getId()),
                Arrays.asList(3, 2)
        );

        // Then
        BigDecimal expectedTotal = new BigDecimal("20.00").multiply(new BigDecimal("3"))
                .add(new BigDecimal("15.00").multiply(new BigDecimal("2")));
        assertThat(order.getTotalAmount()).isEqualByComparingTo(expectedTotal);
    }

    // ManyToMany Relationship Tests

    @Test
    void shouldCreateProductWithCategories() {
        // Given
        Category cat1 = categoryRepository.save(new Category("CAT001", "Electronics", "Electronic devices"));
        Category cat2 = categoryRepository.save(new Category("CAT002", "Gadgets", "Tech gadgets"));

        // When
        Product product = relationshipService.createProductWithCategories(
                "SKU008", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50,
                Arrays.asList(cat1.getId(), cat2.getId())
        );

        // Then
        assertThat(product).isNotNull();
        assertThat(product.getCategories()).hasSize(2);
        assertThat(product.getCategories()).extracting(Category::getCode)
                .containsExactlyInAnyOrder("CAT001", "CAT002");
    }

    @Test
    void shouldCreateCategoryWithProducts() {
        // Given
        Product prod1 = productRepository.save(
                new Product("SKU009", "Mouse", "Wireless mouse", new BigDecimal("29.99"), 100)
        );
        Product prod2 = productRepository.save(
                new Product("SKU010", "Keyboard", "Mechanical keyboard", new BigDecimal("89.99"), 75)
        );

        // When
        Category category = relationshipService.createCategoryWithProducts(
                "CAT003", "Accessories", "Computer accessories",
                Arrays.asList(prod1.getId(), prod2.getId())
        );

        // Then
        assertThat(category).isNotNull();
        assertThat(category.getProducts()).hasSize(2);
    }

    @Test
    void shouldDemonstrateManyToMany() {
        // Given
        Category category = categoryRepository.save(new Category("CAT004", "Books", "Physical books"));
        Product product = relationshipService.createProductWithCategories(
                "SKU011", "Spring Boot Guide", "Comprehensive guide",
                new BigDecimal("49.99"), 100,
                Arrays.asList(category.getId())
        );

        // When/Then - Should not throw exception
        relationshipService.demonstrateManyToMany(product.getId());
    }

    @Test
    void shouldMaintainBidirectionalManyToMany() {
        // Given
        Category category = categoryRepository.save(new Category("CAT005", "Software", "Software products"));
        Product product = relationshipService.createProductWithCategories(
                "SKU012", "IDE License", "Development IDE",
                new BigDecimal("199.99"), 500,
                Arrays.asList(category.getId())
        );

        // When
        Product found = productRepository.findById(product.getId()).orElseThrow();
        Category foundCategory = found.getCategories().get(0);

        // Then
        assertThat(foundCategory.getProducts()).contains(found);
    }

    @Test
    void shouldAllowProductInMultipleCategories() {
        // Given
        Category cat1 = categoryRepository.save(new Category("CAT006", "Premium", "Premium products"));
        Category cat2 = categoryRepository.save(new Category("CAT007", "Featured", "Featured products"));
        Category cat3 = categoryRepository.save(new Category("CAT008", "New", "New arrivals"));

        // When
        Product product = relationshipService.createProductWithCategories(
                "SKU013", "Smart Watch", "Premium smart watch",
                new BigDecimal("299.99"), 30,
                Arrays.asList(cat1.getId(), cat2.getId(), cat3.getId())
        );

        // Then
        assertThat(product.getCategories()).hasSize(3);
    }

    @Test
    void shouldAllowMultipleProductsInSameCategory() {
        // Given
        Category category = categoryRepository.save(new Category("CAT009", "Sports", "Sports equipment"));

        Product prod1 = relationshipService.createProductWithCategories(
                "SKU014", "Basketball", "Official size basketball",
                new BigDecimal("29.99"), 50,
                Arrays.asList(category.getId())
        );

        Product prod2 = relationshipService.createProductWithCategories(
                "SKU015", "Football", "Official size football",
                new BigDecimal("34.99"), 40,
                Arrays.asList(category.getId())
        );

        // When
        Category found = categoryRepository.findById(category.getId()).orElseThrow();

        // Then
        assertThat(found.getProducts()).hasSize(2);
    }

    // Cascade Operations Tests

    @Test
    void shouldDemonstrateCascadeOperations() {
        // Given
        Customer customer = relationshipService.createCustomerWithAddress(
                "Cascade Test", "cascade@example.com", "555-7777",
                "777 Cascade St", "CascadeCity", "CC", "77777", "USA"
        );

        // When/Then - Should not throw exception
        relationshipService.demonstrateCascadeOperations(customer.getId());
    }

    // Fetch Strategies Tests

    @Test
    void shouldDemonstrateFetchStrategies() {
        // Given
        Product product = productRepository.save(
                new Product("SKU016", "Product 16", "Desc 16", new BigDecimal("45.00"), 70)
        );
        Order order = relationshipService.createOrderWithItems(
                "ORD006", "PENDING",
                Arrays.asList(product.getId()),
                Arrays.asList(1)
        );

        // When/Then - Should not throw exception
        relationshipService.demonstrateFetchStrategies(order.getId());
    }

    @Test
    void shouldHandleLazyLoadingOfOrderItems() {
        // Given
        Product product = productRepository.save(
                new Product("SKU017", "Product 17", "Desc 17", new BigDecimal("55.00"), 90)
        );
        Order order = relationshipService.createOrderWithItems(
                "ORD007", "PENDING",
                Arrays.asList(product.getId()),
                Arrays.asList(2)
        );

        // When
        Order found = orderRepository.findById(order.getId()).orElseThrow();

        // Then - Accessing items triggers lazy loading
        assertThat(found.getOrderItems()).isNotEmpty();
    }

    // Sample Data Tests

    @Test
    void shouldCreateSampleData() {
        // When
        relationshipService.createSampleData();

        // Then
        assertThat(categoryRepository.findAll()).isNotEmpty();
        assertThat(productRepository.findAll()).isNotEmpty();
        assertThat(customerRepository.findAll()).isNotEmpty();
    }

    @Test
    void shouldCreateSampleDataWithCorrectRelationships() {
        // When
        relationshipService.createSampleData();

        // Then
        List<Product> products = productRepository.findAll();
        assertThat(products).isNotEmpty();
        assertThat(products.get(0).getCategories()).isNotEmpty();

        List<Customer> customers = customerRepository.findAll();
        assertThat(customers).isNotEmpty();
        assertThat(customers.get(0).getAddress()).isNotNull();
    }

    // Error Handling Tests

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        // When/Then
        assertThatThrownBy(() ->
                relationshipService.createOrderWithItems(
                        "ORD999", "PENDING",
                        Arrays.asList(999L),
                        Arrays.asList(1)
                )
        ).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    void shouldThrowExceptionWhenCategoryNotFound() {
        // When/Then
        assertThatThrownBy(() ->
                relationshipService.createProductWithCategories(
                        "SKU999", "Test", "Test",
                        new BigDecimal("10.00"), 10,
                        Arrays.asList(999L)
                )
        ).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Category not found");
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // When/Then
        assertThatThrownBy(() ->
                relationshipService.demonstrateOneToOne(999L)
        ).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        // When/Then
        assertThatThrownBy(() ->
                relationshipService.demonstrateOneToMany(999L)
        ).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Order not found");
    }

    // OrphanRemoval Tests

    @Test
    void shouldRemoveOrphanedOrderItems() {
        // Given
        Product product = productRepository.save(
                new Product("SKU018", "Product 18", "Desc 18", new BigDecimal("60.00"), 80)
        );
        Order order = relationshipService.createOrderWithItems(
                "ORD008", "PENDING",
                Arrays.asList(product.getId()),
                Arrays.asList(3)
        );
        Long itemId = order.getOrderItems().get(0).getId();

        // When
        order.getOrderItems().clear();
        orderRepository.save(order);

        // Then
        assertThat(orderItemRepository.findById(itemId)).isEmpty();
    }

    @Test
    void shouldRemoveOrphanedAddress() {
        // Given
        Customer customer = relationshipService.createCustomerWithAddress(
                "Orphan Test", "orphan@example.com", "555-8888",
                "888 Orphan St", "OrphanCity", "OC", "88888", "USA"
        );
        Long addressId = customer.getAddress().getId();

        // When
        customer.setAddress(null);
        customerRepository.save(customer);

        // Then
        assertThat(addressRepository.findById(addressId)).isEmpty();
    }
}
