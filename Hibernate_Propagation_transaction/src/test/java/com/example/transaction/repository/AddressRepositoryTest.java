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
class AddressRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AddressRepository addressRepository;

    private Address testAddress;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer("John Doe", "john.doe@example.com", "555-1234");
        testAddress = new Address("123 Main St", "Springfield", "IL", "62701", "USA");
        testAddress.setCustomer(testCustomer);
    }

    @Test
    void shouldSaveAddress() {
        // Given
        entityManager.persist(testCustomer);
        entityManager.flush();

        // When
        Address saved = addressRepository.save(testAddress);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStreet()).isEqualTo("123 Main St");
        assertThat(saved.getCity()).isEqualTo("Springfield");
        assertThat(saved.getState()).isEqualTo("IL");
        assertThat(saved.getZipCode()).isEqualTo("62701");
        assertThat(saved.getCountry()).isEqualTo("USA");
    }

    @Test
    void shouldFindAddressById() {
        // Given
        entityManager.persist(testCustomer);
        Address saved = entityManager.persistAndFlush(testAddress);
        entityManager.clear();

        // When
        Optional<Address> found = addressRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getStreet()).isEqualTo("123 Main St");
        assertThat(found.get().getCity()).isEqualTo("Springfield");
    }

    @Test
    void shouldFindAddressesByCity() {
        // Given
        Customer customer2 = new Customer("Jane Smith", "jane@example.com", "555-5678");
        Address address2 = new Address("456 Oak Ave", "Springfield", "IL", "62702", "USA");
        address2.setCustomer(customer2);

        Customer customer3 = new Customer("Bob Johnson", "bob@example.com", "555-9999");
        Address address3 = new Address("789 Elm St", "Chicago", "IL", "60601", "USA");
        address3.setCustomer(customer3);

        entityManager.persist(testCustomer);
        entityManager.persist(testAddress);
        entityManager.persist(customer2);
        entityManager.persist(address2);
        entityManager.persist(customer3);
        entityManager.persist(address3);
        entityManager.flush();

        // When
        List<Address> springfieldAddresses = addressRepository.findByCity("Springfield");

        // Then
        assertThat(springfieldAddresses).hasSize(2);
        assertThat(springfieldAddresses).extracting(Address::getCity)
                .containsOnly("Springfield");
    }

    @Test
    void shouldFindAddressesByState() {
        // Given
        Customer customer2 = new Customer("Jane Smith", "jane@example.com", "555-5678");
        Address address2 = new Address("456 Oak Ave", "Chicago", "IL", "60601", "USA");
        address2.setCustomer(customer2);

        Customer customer3 = new Customer("Bob Johnson", "bob@example.com", "555-9999");
        Address address3 = new Address("789 Elm St", "New York", "NY", "10001", "USA");
        address3.setCustomer(customer3);

        entityManager.persist(testCustomer);
        entityManager.persist(testAddress);
        entityManager.persist(customer2);
        entityManager.persist(address2);
        entityManager.persist(customer3);
        entityManager.persist(address3);
        entityManager.flush();

        // When
        List<Address> illinoisAddresses = addressRepository.findByState("IL");

        // Then
        assertThat(illinoisAddresses).hasSize(2);
        assertThat(illinoisAddresses).extracting(Address::getState)
                .containsOnly("IL");
    }

    @Test
    void shouldReturnEmptyListWhenCityNotFound() {
        // When
        List<Address> addresses = addressRepository.findByCity("NonexistentCity");

        // Then
        assertThat(addresses).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenStateNotFound() {
        // When
        List<Address> addresses = addressRepository.findByState("XX");

        // Then
        assertThat(addresses).isEmpty();
    }

    @Test
    void shouldFindAllAddresses() {
        // Given
        Customer customer2 = new Customer("Jane Smith", "jane@example.com", "555-5678");
        Address address2 = new Address("456 Oak Ave", "Chicago", "IL", "60601", "USA");
        address2.setCustomer(customer2);

        entityManager.persist(testCustomer);
        entityManager.persist(testAddress);
        entityManager.persist(customer2);
        entityManager.persist(address2);
        entityManager.flush();

        // When
        List<Address> addresses = addressRepository.findAll();

        // Then
        assertThat(addresses).hasSize(2);
        assertThat(addresses).extracting(Address::getCity)
                .containsExactlyInAnyOrder("Springfield", "Chicago");
    }

    @Test
    void shouldUpdateAddress() {
        // Given
        entityManager.persist(testCustomer);
        Address saved = entityManager.persistAndFlush(testAddress);
        entityManager.clear();

        // When
        saved.setStreet("456 Updated St");
        saved.setCity("NewCity");
        Address updated = addressRepository.save(saved);

        // Then
        assertThat(updated.getStreet()).isEqualTo("456 Updated St");
        assertThat(updated.getCity()).isEqualTo("NewCity");
    }

    @Test
    void shouldDeleteAddress() {
        // Given
        entityManager.persist(testCustomer);
        Address saved = entityManager.persistAndFlush(testAddress);
        Long addressId = saved.getId();

        // When
        addressRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<Address> found = addressRepository.findById(addressId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldMaintainRelationshipWithCustomer() {
        // Given
        entityManager.persist(testCustomer);
        Address saved = entityManager.persistAndFlush(testAddress);
        entityManager.clear();

        // When
        Address found = addressRepository.findById(saved.getId()).orElseThrow();

        // Then
        assertThat(found.getCustomer()).isNotNull();
        assertThat(found.getCustomer().getName()).isEqualTo("John Doe");
    }

    @Test
    void shouldHandleLazyLoadingOfCustomer() {
        // Given
        entityManager.persist(testCustomer);
        Address saved = entityManager.persistAndFlush(testAddress);
        entityManager.clear();

        // When
        Address found = addressRepository.findById(saved.getId()).orElseThrow();

        // Then - Customer should be lazily loaded
        assertThat(found.getCustomer()).isNotNull();
        assertThat(found.getCustomer().getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldHandleNullCountry() {
        // Given
        Address addressNoCountry = new Address("123 Main St", "Springfield", "IL", "62701", null);
        addressNoCountry.setCustomer(testCustomer);
        entityManager.persist(testCustomer);

        // When
        Address saved = addressRepository.save(addressNoCountry);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getCountry()).isNull();
    }

    @Test
    void shouldHandleMultipleAddressesInSameCity() {
        // Given
        Customer customer2 = new Customer("Jane Smith", "jane@example.com", "555-5678");
        Address address2 = new Address("456 Oak Ave", "Springfield", "IL", "62702", "USA");
        address2.setCustomer(customer2);

        Customer customer3 = new Customer("Bob Johnson", "bob@example.com", "555-9999");
        Address address3 = new Address("789 Elm St", "Springfield", "IL", "62703", "USA");
        address3.setCustomer(customer3);

        entityManager.persist(testCustomer);
        entityManager.persist(testAddress);
        entityManager.persist(customer2);
        entityManager.persist(address2);
        entityManager.persist(customer3);
        entityManager.persist(address3);
        entityManager.flush();

        // When
        List<Address> addresses = addressRepository.findByCity("Springfield");

        // Then
        assertThat(addresses).hasSize(3);
        assertThat(addresses).extracting(Address::getStreet)
                .containsExactlyInAnyOrder("123 Main St", "456 Oak Ave", "789 Elm St");
    }

    @Test
    void shouldHandleDifferentZipCodesInSameCity() {
        // Given
        Customer customer2 = new Customer("Jane Smith", "jane@example.com", "555-5678");
        Address address2 = new Address("456 Oak Ave", "Springfield", "IL", "62702", "USA");
        address2.setCustomer(customer2);

        entityManager.persist(testCustomer);
        entityManager.persist(testAddress);
        entityManager.persist(customer2);
        entityManager.persist(address2);
        entityManager.flush();

        // When
        List<Address> addresses = addressRepository.findByCity("Springfield");

        // Then
        assertThat(addresses).hasSize(2);
        assertThat(addresses).extracting(Address::getZipCode)
                .containsExactlyInAnyOrder("62701", "62702");
    }
}
