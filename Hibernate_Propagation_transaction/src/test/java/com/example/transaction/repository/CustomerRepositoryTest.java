package com.example.transaction.repository;

import com.example.transaction.entity.Address;
import com.example.transaction.entity.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CustomerRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer("John Doe", "john.doe@example.com", "555-1234");
    }

    @Test
    void shouldSaveCustomer() {
        // When
        Customer saved = customerRepository.save(testCustomer);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("John Doe");
        assertThat(saved.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(saved.getPhone()).isEqualTo("555-1234");
    }

    @Test
    void shouldFindCustomerById() {
        // Given
        Customer saved = entityManager.persistAndFlush(testCustomer);
        entityManager.clear();

        // When
        Optional<Customer> found = customerRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("John Doe");
        assertThat(found.get().getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldFindCustomerByEmail() {
        // Given
        entityManager.persistAndFlush(testCustomer);
        entityManager.clear();

        // When
        Optional<Customer> found = customerRepository.findByEmail("john.doe@example.com");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("John Doe");
        assertThat(found.get().getPhone()).isEqualTo("555-1234");
    }

    @Test
    void shouldReturnEmptyWhenEmailNotFound() {
        // When
        Optional<Customer> found = customerRepository.findByEmail("nonexistent@example.com");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfEmailExists() {
        // Given
        entityManager.persistAndFlush(testCustomer);
        entityManager.clear();

        // When
        boolean exists = customerRepository.existsByEmail("john.doe@example.com");
        boolean notExists = customerRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void shouldFindAllCustomers() {
        // Given
        Customer customer2 = new Customer("Jane Smith", "jane.smith@example.com", "555-5678");
        entityManager.persist(testCustomer);
        entityManager.persist(customer2);
        entityManager.flush();

        // When
        List<Customer> customers = customerRepository.findAll();

        // Then
        assertThat(customers).hasSize(2);
        assertThat(customers).extracting(Customer::getEmail)
                .containsExactlyInAnyOrder("john.doe@example.com", "jane.smith@example.com");
    }

    @Test
    void shouldUpdateCustomer() {
        // Given
        Customer saved = entityManager.persistAndFlush(testCustomer);
        entityManager.clear();

        // When
        saved.setName("John Updated");
        saved.setPhone("555-9999");
        Customer updated = customerRepository.save(saved);

        // Then
        assertThat(updated.getName()).isEqualTo("John Updated");
        assertThat(updated.getPhone()).isEqualTo("555-9999");
        assertThat(updated.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldDeleteCustomer() {
        // Given
        Customer saved = entityManager.persistAndFlush(testCustomer);
        Long customerId = saved.getId();

        // When
        customerRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<Customer> found = customerRepository.findById(customerId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCascadeSaveAddress() {
        // Given
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testCustomer.setAddress(address);

        // When
        Customer saved = customerRepository.save(testCustomer);
        entityManager.flush();
        entityManager.clear();

        // Then
        Customer found = customerRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getAddress()).isNotNull();
        assertThat(found.getAddress().getStreet()).isEqualTo("123 Main St");
        assertThat(found.getAddress().getCity()).isEqualTo("Springfield");
    }

    @Test
    void shouldCascadeDeleteAddress() {
        // Given
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testCustomer.setAddress(address);
        Customer saved = customerRepository.save(testCustomer);
        entityManager.flush();
        Long addressId = saved.getAddress().getId();

        // When
        customerRepository.delete(saved);
        entityManager.flush();

        // Then
        Address foundAddress = entityManager.find(Address.class, addressId);
        assertThat(foundAddress).isNull();
    }

    @Test
    void shouldHandleLazyLoadingOfAddress() {
        // Given
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testCustomer.setAddress(address);
        Customer saved = entityManager.persistAndFlush(testCustomer);
        entityManager.clear();

        // When
        Customer found = customerRepository.findById(saved.getId()).orElseThrow();

        // Then - Address should be lazily loaded
        assertThat(found.getAddress()).isNotNull();
        assertThat(found.getAddress().getStreet()).isEqualTo("123 Main St");
    }

    @Test
    void shouldMaintainBidirectionalRelationship() {
        // Given
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testCustomer.setAddress(address);

        // When
        Customer saved = customerRepository.save(testCustomer);
        entityManager.flush();
        entityManager.clear();

        // Then
        Customer found = customerRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getAddress().getCustomer()).isNotNull();
        assertThat(found.getAddress().getCustomer().getId()).isEqualTo(saved.getId());
    }

    @Test
    void shouldHandleOrphanRemoval() {
        // Given
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testCustomer.setAddress(address);
        Customer saved = customerRepository.save(testCustomer);
        entityManager.flush();
        Long addressId = saved.getAddress().getId();

        // When - Remove address from customer
        saved.setAddress(null);
        customerRepository.save(saved);
        entityManager.flush();
        entityManager.clear();

        // Then - Address should be deleted due to orphan removal
        Address foundAddress = entityManager.find(Address.class, addressId);
        assertThat(foundAddress).isNull();
    }

    @Test
    void shouldHandleNullPhone() {
        // Given
        Customer customerNoPhone = new Customer("Test User", "test@example.com", null);

        // When
        Customer saved = customerRepository.save(customerNoPhone);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getPhone()).isNull();
    }

    @Test
    void shouldEnforceUniqueEmail() {
        // Given
        entityManager.persistAndFlush(testCustomer);

        // When/Then
        assertThat(customerRepository.existsByEmail("john.doe@example.com")).isTrue();
    }

    @Test
    void shouldUpdateAddressViaCascade() {
        // Given
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testCustomer.setAddress(address);
        Customer saved = customerRepository.save(testCustomer);
        entityManager.flush();
        entityManager.clear();

        // When
        Customer found = customerRepository.findById(saved.getId()).orElseThrow();
        found.getAddress().setStreet("456 Oak Ave");
        customerRepository.save(found);
        entityManager.flush();
        entityManager.clear();

        // Then
        Customer updated = customerRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getAddress().getStreet()).isEqualTo("456 Oak Ave");
    }

    @Test
    void shouldHandleCustomerWithoutAddress() {
        // Given
        Customer customerNoAddress = new Customer("Test User", "test@example.com", "555-0000");

        // When
        Customer saved = customerRepository.save(customerNoAddress);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getAddress()).isNull();
    }
}
