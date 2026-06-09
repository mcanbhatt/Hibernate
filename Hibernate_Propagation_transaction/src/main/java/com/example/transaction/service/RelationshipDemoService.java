package com.example.transaction.service;

import com.example.transaction.entity.*;
import com.example.transaction.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RelationshipDemoService {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // OneToOne Bidirectional Relationship Demo
    @Transactional
    public Customer createCustomerWithAddress(String name, String email, String phone,
                                             String street, String city, String state,
                                             String zipCode, String country) {
        log.info("=== Demonstrating OneToOne Bidirectional Relationship ===");

        // Create customer
        Customer customer = new Customer(name, email, phone);

        // Create address
        Address address = new Address(street, city, state, zipCode, country);

        // Set bidirectional relationship using helper method
        customer.setAddress(address);

        // Save (cascade will save address too)
        Customer savedCustomer = customerRepository.save(customer);

        log.info("Customer created with ID: {}", savedCustomer.getId());
        log.info("Address created with ID: {}", savedCustomer.getAddress().getId());
        log.info("Bidirectional link established");

        return savedCustomer;
    }

    @Transactional(readOnly = true)
    public void demonstrateOneToOne(Long customerId) {
        log.info("=== Reading OneToOne Relationship ===");

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        log.info("Customer: {}", customer.getName());
        log.info("Address: {}, {}", customer.getAddress().getStreet(), customer.getAddress().getCity());
        log.info("Navigating back from Address to Customer: {}", customer.getAddress().getCustomer().getName());
    }

    // OneToMany/ManyToOne Bidirectional Relationship Demo
    @Transactional
    public Order createOrderWithItems(String orderNumber, String status,
                                     List<Long> productIds, List<Integer> quantities) {
        log.info("=== Demonstrating OneToMany/ManyToOne Bidirectional Relationship ===");

        // Create order
        Order order = new Order(orderNumber, status, BigDecimal.ZERO);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Add order items
        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            Integer quantity = quantities.get(i);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = new OrderItem(product, quantity, product.getPrice(), subtotal);

            // Use helper method to establish bidirectional relationship
            order.addOrderItem(orderItem);

            log.info("Added item: {} x {} = {}", product.getName(), quantity, subtotal);
        }

        order.setTotalAmount(totalAmount);

        // Save (cascade will save order items too)
        Order savedOrder = orderRepository.save(order);

        log.info("Order created with ID: {}, Total: {}", savedOrder.getId(), savedOrder.getTotalAmount());
        log.info("Order has {} items", savedOrder.getOrderItems().size());

        return savedOrder;
    }

    @Transactional(readOnly = true)
    public void demonstrateOneToMany(Long orderId) {
        log.info("=== Reading OneToMany/ManyToOne Relationship ===");

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        log.info("Order: {}, Status: {}", order.getOrderNumber(), order.getStatus());
        log.info("Order has {} items:", order.getOrderItems().size());

        for (OrderItem item : order.getOrderItems()) {
            log.info("  - {} x {} = {}",
                item.getProduct().getName(),
                item.getQuantity(),
                item.getSubtotal());
            log.info("    Navigating back from OrderItem to Order: {}", item.getOrder().getOrderNumber());
        }
    }

    // ManyToMany Bidirectional Relationship Demo
    @Transactional
    public Product createProductWithCategories(String sku, String name, String description,
                                              BigDecimal price, Integer stockQuantity,
                                              List<Long> categoryIds) {
        log.info("=== Demonstrating ManyToMany Bidirectional Relationship ===");

        // Create product
        Product product = new Product(sku, name, description, price, stockQuantity);

        // Add categories
        for (Long categoryId : categoryIds) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found: " + categoryId));

            // Use helper method to establish bidirectional relationship
            product.addCategory(category);

            log.info("Added category: {}", category.getName());
        }

        // Save
        Product savedProduct = productRepository.save(product);

        log.info("Product created with ID: {}", savedProduct.getId());
        log.info("Product belongs to {} categories", savedProduct.getCategories().size());

        return savedProduct;
    }

    @Transactional
    public Category createCategoryWithProducts(String code, String name, String description,
                                              List<Long> productIds) {
        log.info("=== Demonstrating ManyToMany Bidirectional Relationship (inverse side) ===");

        // Create category
        Category category = new Category(code, name, description);
        categoryRepository.save(category);

        // Add products
        for (Long productId : productIds) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

            // Use helper method to establish bidirectional relationship
            product.addCategory(category);
            productRepository.save(product);

            log.info("Added product: {}", product.getName());
        }

        log.info("Category created with ID: {}", category.getId());
        log.info("Category has {} products", category.getProducts().size());

        return category;
    }

    @Transactional(readOnly = true)
    public void demonstrateManyToMany(Long productId) {
        log.info("=== Reading ManyToMany Relationship ===");

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        log.info("Product: {}", product.getName());
        log.info("Product belongs to {} categories:", product.getCategories().size());

        for (Category category : product.getCategories()) {
            log.info("  - {}", category.getName());
            log.info("    Category has {} products", category.getProducts().size());
            log.info("    Navigating back - one of the products: {}",
                category.getProducts().stream()
                    .filter(p -> p.getId().equals(productId))
                    .findFirst()
                    .map(Product::getName)
                    .orElse("N/A"));
        }
    }

    // Cascade Operations Demo
    @Transactional
    public void demonstrateCascadeOperations(Long customerId) {
        log.info("=== Demonstrating Cascade Operations ===");

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Update address (cascade will persist the change)
        if (customer.getAddress() != null) {
            Address address = customer.getAddress();
            address.setStreet("Updated Street 456");
            customerRepository.save(customer);
            log.info("Address updated via cascade from Customer");
        }

        // Delete customer (cascade will delete address due to orphanRemoval)
        log.info("Deleting customer will cascade delete address");
        customerRepository.delete(customer);
        log.info("Customer and Address deleted via cascade");
    }

    @Transactional
    public void demonstrateFetchStrategies(Long orderId) {
        log.info("=== Demonstrating Fetch Strategies ===");

        // Lazy loading demo
        log.info("Fetching order (OrderItems are LAZY)...");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        log.info("Order fetched: {}", order.getOrderNumber());
        log.info("OrderItems not loaded yet (LAZY)");

        // Trigger lazy loading
        log.info("Accessing OrderItems triggers lazy loading...");
        int itemCount = order.getOrderItems().size();
        log.info("OrderItems loaded: {} items", itemCount);
    }

    // Helper method to create sample data
    @Transactional
    public void createSampleData() {
        log.info("=== Creating Sample Data ===");

        // Create categories
        Category electronics = new Category("ELEC", "Electronics", "Electronic devices and accessories");
        Category books = new Category("BOOK", "Books", "Physical and digital books");
        Category clothing = new Category("CLTH", "Clothing", "Apparel and fashion");

        categoryRepository.save(electronics);
        categoryRepository.save(books);
        categoryRepository.save(clothing);

        log.info("Categories created");

        // Create products
        Product laptop = new Product("LAPTOP001", "Gaming Laptop", "High performance gaming laptop",
                                    new BigDecimal("1299.99"), 50);
        Product mouse = new Product("MOUSE001", "Wireless Mouse", "Ergonomic wireless mouse",
                                   new BigDecimal("29.99"), 200);
        Product book = new Product("BOOK001", "Spring Boot Guide", "Comprehensive Spring Boot guide",
                                  new BigDecimal("49.99"), 100);

        laptop.addCategory(electronics);
        mouse.addCategory(electronics);
        book.addCategory(books);

        productRepository.save(laptop);
        productRepository.save(mouse);
        productRepository.save(book);

        log.info("Products created with categories");

        // Create customer with address
        Customer customer = new Customer("John Doe", "john.doe@example.com", "555-1234");
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        customer.setAddress(address);
        customerRepository.save(customer);

        log.info("Customer created with address");

        log.info("Sample data creation completed");
    }
}
