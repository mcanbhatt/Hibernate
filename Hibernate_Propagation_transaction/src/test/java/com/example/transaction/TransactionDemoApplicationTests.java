package com.example.transaction;

import com.example.transaction.controller.RelationshipController;
import com.example.transaction.controller.TransactionIsolationController;
import com.example.transaction.controller.TransactionPropagationController;
import com.example.transaction.repository.*;
import com.example.transaction.service.RelationshipDemoService;
import com.example.transaction.service.TransactionIsolationService;
import com.example.transaction.service.TransactionPropagationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TransactionDemoApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    // Repositories
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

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

    // Services
    @Autowired
    private TransactionPropagationService transactionPropagationService;

    @Autowired
    private TransactionIsolationService transactionIsolationService;

    @Autowired
    private RelationshipDemoService relationshipDemoService;

    // Controllers
    @Autowired
    private TransactionPropagationController transactionPropagationController;

    @Autowired
    private TransactionIsolationController transactionIsolationController;

    @Autowired
    private RelationshipController relationshipController;

    @Test
    void contextLoads() {
        assertThat(applicationContext).isNotNull();
    }

    // Repository Tests

    @Test
    void shouldLoadAccountRepository() {
        assertThat(accountRepository).isNotNull();
    }

    @Test
    void shouldLoadTransactionLogRepository() {
        assertThat(transactionLogRepository).isNotNull();
    }

    @Test
    void shouldLoadCustomerRepository() {
        assertThat(customerRepository).isNotNull();
    }

    @Test
    void shouldLoadAddressRepository() {
        assertThat(addressRepository).isNotNull();
    }

    @Test
    void shouldLoadOrderRepository() {
        assertThat(orderRepository).isNotNull();
    }

    @Test
    void shouldLoadOrderItemRepository() {
        assertThat(orderItemRepository).isNotNull();
    }

    @Test
    void shouldLoadProductRepository() {
        assertThat(productRepository).isNotNull();
    }

    @Test
    void shouldLoadCategoryRepository() {
        assertThat(categoryRepository).isNotNull();
    }

    // Service Tests

    @Test
    void shouldLoadTransactionPropagationService() {
        assertThat(transactionPropagationService).isNotNull();
    }

    @Test
    void shouldLoadTransactionIsolationService() {
        assertThat(transactionIsolationService).isNotNull();
    }

    @Test
    void shouldLoadRelationshipDemoService() {
        assertThat(relationshipDemoService).isNotNull();
    }

    // Controller Tests

    @Test
    void shouldLoadTransactionPropagationController() {
        assertThat(transactionPropagationController).isNotNull();
    }

    @Test
    void shouldLoadTransactionIsolationController() {
        assertThat(transactionIsolationController).isNotNull();
    }

    @Test
    void shouldLoadRelationshipController() {
        assertThat(relationshipController).isNotNull();
    }

    // Repository Beans Tests

    @Test
    void shouldHaveAccountRepositoryBean() {
        assertThat(applicationContext.containsBean("accountRepository")).isTrue();
    }

    @Test
    void shouldHaveTransactionLogRepositoryBean() {
        assertThat(applicationContext.containsBean("transactionLogRepository")).isTrue();
    }

    @Test
    void shouldHaveCustomerRepositoryBean() {
        assertThat(applicationContext.containsBean("customerRepository")).isTrue();
    }

    @Test
    void shouldHaveAddressRepositoryBean() {
        assertThat(applicationContext.containsBean("addressRepository")).isTrue();
    }

    @Test
    void shouldHaveOrderRepositoryBean() {
        assertThat(applicationContext.containsBean("orderRepository")).isTrue();
    }

    @Test
    void shouldHaveOrderItemRepositoryBean() {
        assertThat(applicationContext.containsBean("orderItemRepository")).isTrue();
    }

    @Test
    void shouldHaveProductRepositoryBean() {
        assertThat(applicationContext.containsBean("productRepository")).isTrue();
    }

    @Test
    void shouldHaveCategoryRepositoryBean() {
        assertThat(applicationContext.containsBean("categoryRepository")).isTrue();
    }

    // Service Beans Tests

    @Test
    void shouldHaveTransactionPropagationServiceBean() {
        assertThat(applicationContext.containsBean("transactionPropagationService")).isTrue();
    }

    @Test
    void shouldHaveTransactionIsolationServiceBean() {
        assertThat(applicationContext.containsBean("transactionIsolationService")).isTrue();
    }

    @Test
    void shouldHaveRelationshipDemoServiceBean() {
        assertThat(applicationContext.containsBean("relationshipDemoService")).isTrue();
    }

    // Controller Beans Tests

    @Test
    void shouldHaveTransactionPropagationControllerBean() {
        assertThat(applicationContext.containsBean("transactionPropagationController")).isTrue();
    }

    @Test
    void shouldHaveTransactionIsolationControllerBean() {
        assertThat(applicationContext.containsBean("transactionIsolationController")).isTrue();
    }

    @Test
    void shouldHaveRelationshipControllerBean() {
        assertThat(applicationContext.containsBean("relationshipController")).isTrue();
    }

    // Repository Interface Tests

    @Test
    void shouldVerifyRepositoriesImplementJpaRepository() {
        assertThat(accountRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(transactionLogRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(customerRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(addressRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(orderRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(orderItemRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(productRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
        assertThat(categoryRepository).isInstanceOf(org.springframework.data.jpa.repository.JpaRepository.class);
    }

    // Service Dependency Injection Tests

    @Test
    void shouldInjectRepositoriesIntoTransactionPropagationService() {
        assertThat(transactionPropagationService).hasFieldOrProperty("accountRepository");
        assertThat(transactionPropagationService).hasFieldOrProperty("transactionLogRepository");
    }

    @Test
    void shouldInjectRepositoriesIntoTransactionIsolationService() {
        assertThat(transactionIsolationService).hasFieldOrProperty("accountRepository");
        assertThat(transactionIsolationService).hasFieldOrProperty("transactionLogRepository");
    }

    @Test
    void shouldInjectRepositoriesIntoRelationshipDemoService() {
        assertThat(relationshipDemoService).hasFieldOrProperty("customerRepository");
        assertThat(relationshipDemoService).hasFieldOrProperty("addressRepository");
        assertThat(relationshipDemoService).hasFieldOrProperty("orderRepository");
        assertThat(relationshipDemoService).hasFieldOrProperty("productRepository");
        assertThat(relationshipDemoService).hasFieldOrProperty("categoryRepository");
    }

    // Controller Dependency Injection Tests

    @Test
    void shouldInjectServiceIntoTransactionPropagationController() {
        assertThat(transactionPropagationController).hasFieldOrProperty("propagationService");
    }

    @Test
    void shouldInjectServiceIntoTransactionIsolationController() {
        assertThat(transactionIsolationController).hasFieldOrProperty("isolationService");
    }

    @Test
    void shouldInjectServiceIntoRelationshipController() {
        assertThat(relationshipController).hasFieldOrProperty("relationshipService");
    }

    // Additional Configuration Tests

    @Test
    void shouldHaveDataSourceBean() {
        assertThat(applicationContext.containsBean("dataSource")).isTrue();
    }

    @Test
    void shouldHaveEntityManagerFactoryBean() {
        assertThat(applicationContext.containsBean("entityManagerFactory")).isTrue();
    }

    @Test
    void shouldHaveTransactionManagerBean() {
        assertThat(applicationContext.containsBean("transactionManager")).isTrue();
    }

    @Test
    void shouldHaveJpaRepositoriesEnabled() {
        assertThat(accountRepository).isNotNull();
        assertThat(customerRepository).isNotNull();
        assertThat(productRepository).isNotNull();
    }

    @Test
    void shouldEnableTransactionManagement() {
        assertThat(applicationContext.getBean("transactionManager")).isNotNull();
    }

    // Application Properties Tests

    @Test
    void shouldLoadApplicationProperties() {
        assertThat(applicationContext.getEnvironment().getProperty("spring.application.name")).isNotNull();
    }

    // Component Scan Tests

    @Test
    void shouldScanRepositoryPackage() {
        assertThat(applicationContext.containsBean("accountRepository")).isTrue();
        assertThat(applicationContext.containsBean("transactionLogRepository")).isTrue();
    }

    @Test
    void shouldScanServicePackage() {
        assertThat(applicationContext.containsBean("transactionPropagationService")).isTrue();
        assertThat(applicationContext.containsBean("transactionIsolationService")).isTrue();
        assertThat(applicationContext.containsBean("relationshipDemoService")).isTrue();
    }

    @Test
    void shouldScanControllerPackage() {
        assertThat(applicationContext.containsBean("transactionPropagationController")).isTrue();
        assertThat(applicationContext.containsBean("transactionIsolationController")).isTrue();
        assertThat(applicationContext.containsBean("relationshipController")).isTrue();
    }

    // Health Check Tests

    @Test
    void shouldVerifyAllComponentsAreHealthy() {
        // Repositories
        assertThat(accountRepository).isNotNull();
        assertThat(transactionLogRepository).isNotNull();
        assertThat(customerRepository).isNotNull();
        assertThat(addressRepository).isNotNull();
        assertThat(orderRepository).isNotNull();
        assertThat(orderItemRepository).isNotNull();
        assertThat(productRepository).isNotNull();
        assertThat(categoryRepository).isNotNull();

        // Services
        assertThat(transactionPropagationService).isNotNull();
        assertThat(transactionIsolationService).isNotNull();
        assertThat(relationshipDemoService).isNotNull();

        // Controllers
        assertThat(transactionPropagationController).isNotNull();
        assertThat(transactionIsolationController).isNotNull();
        assertThat(relationshipController).isNotNull();
    }
}
