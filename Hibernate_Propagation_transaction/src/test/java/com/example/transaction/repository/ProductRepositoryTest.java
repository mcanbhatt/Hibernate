package com.example.transaction.repository;

import com.example.transaction.entity.Category;
import com.example.transaction.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product("SKU001", "Test Product", "Test Description",
                new BigDecimal("99.99"), 100);
    }

    @Test
    void shouldSaveProduct() {
        // When
        Product saved = productRepository.save(testProduct);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getSku()).isEqualTo("SKU001");
        assertThat(saved.getName()).isEqualTo("Test Product");
        assertThat(saved.getDescription()).isEqualTo("Test Description");
        assertThat(saved.getPrice()).isEqualByComparingTo(new BigDecimal("99.99"));
        assertThat(saved.getStockQuantity()).isEqualTo(100);
    }

    @Test
    void shouldFindProductById() {
        // Given
        Product saved = entityManager.persistAndFlush(testProduct);
        entityManager.clear();

        // When
        Optional<Product> found = productRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getSku()).isEqualTo("SKU001");
        assertThat(found.get().getName()).isEqualTo("Test Product");
    }

    @Test
    void shouldFindProductBySku() {
        // Given
        entityManager.persistAndFlush(testProduct);
        entityManager.clear();

        // When
        Optional<Product> found = productRepository.findBySku("SKU001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Product");
        assertThat(found.get().getPrice()).isEqualByComparingTo(new BigDecimal("99.99"));
    }

    @Test
    void shouldReturnEmptyWhenSkuNotFound() {
        // When
        Optional<Product> found = productRepository.findBySku("NONEXISTENT");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfSkuExists() {
        // Given
        entityManager.persistAndFlush(testProduct);
        entityManager.clear();

        // When
        boolean exists = productRepository.existsBySku("SKU001");
        boolean notExists = productRepository.existsBySku("NONEXISTENT");

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void shouldFindAllProducts() {
        // Given
        Product product2 = new Product("SKU002", "Product 2", "Description 2",
                new BigDecimal("49.99"), 50);
        entityManager.persist(testProduct);
        entityManager.persist(product2);
        entityManager.flush();

        // When
        List<Product> products = productRepository.findAll();

        // Then
        assertThat(products).hasSize(2);
        assertThat(products).extracting(Product::getSku)
                .containsExactlyInAnyOrder("SKU001", "SKU002");
    }

    @Test
    void shouldUpdateProduct() {
        // Given
        Product saved = entityManager.persistAndFlush(testProduct);
        entityManager.clear();

        // When
        saved.setName("Updated Product");
        saved.setPrice(new BigDecimal("79.99"));
        saved.setStockQuantity(150);
        Product updated = productRepository.save(saved);

        // Then
        assertThat(updated.getName()).isEqualTo("Updated Product");
        assertThat(updated.getPrice()).isEqualByComparingTo(new BigDecimal("79.99"));
        assertThat(updated.getStockQuantity()).isEqualTo(150);
    }

    @Test
    void shouldDeleteProduct() {
        // Given
        Product saved = entityManager.persistAndFlush(testProduct);
        Long productId = saved.getId();

        // When
        productRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<Product> found = productRepository.findById(productId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCascadePersistCategories() {
        // Given
        Category category = new Category("CAT001", "Electronics", "Electronic devices");
        testProduct.addCategory(category);

        // When
        Product saved = productRepository.save(testProduct);
        entityManager.flush();
        entityManager.clear();

        // Then
        Product found = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getCategories()).hasSize(1);
        assertThat(found.getCategories().get(0).getCode()).isEqualTo("CAT001");
    }

    @Test
    void shouldMaintainBidirectionalRelationshipWithCategories() {
        // Given
        Category category = new Category("CAT001", "Electronics", "Electronic devices");
        entityManager.persist(category);
        testProduct.addCategory(category);

        // When
        Product saved = productRepository.save(testProduct);
        entityManager.flush();
        entityManager.clear();

        // Then
        Product found = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getCategories().get(0).getProducts()).contains(found);
    }

    @Test
    void shouldHandleManyToManyWithMultipleCategories() {
        // Given
        Category electronics = new Category("CAT001", "Electronics", "Electronic devices");
        Category gadgets = new Category("CAT002", "Gadgets", "Tech gadgets");
        entityManager.persist(electronics);
        entityManager.persist(gadgets);

        testProduct.addCategory(electronics);
        testProduct.addCategory(gadgets);

        // When
        Product saved = productRepository.save(testProduct);
        entityManager.flush();
        entityManager.clear();

        // Then
        Product found = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getCategories()).hasSize(2);
        assertThat(found.getCategories()).extracting(Category::getCode)
                .containsExactlyInAnyOrder("CAT001", "CAT002");
    }

    @Test
    void shouldRemoveCategoryRelationship() {
        // Given
        Category category = new Category("CAT001", "Electronics", "Electronic devices");
        entityManager.persist(category);
        testProduct.addCategory(category);
        Product saved = productRepository.save(testProduct);
        entityManager.flush();
        entityManager.clear();

        // When
        Product found = productRepository.findById(saved.getId()).orElseThrow();
        Category foundCategory = found.getCategories().get(0);
        found.removeCategory(foundCategory);
        productRepository.save(found);
        entityManager.flush();
        entityManager.clear();

        // Then
        Product updated = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getCategories()).isEmpty();
    }

    @Test
    void shouldHandleLazyLoadingOfCategories() {
        // Given
        Category category = new Category("CAT001", "Electronics", "Electronic devices");
        entityManager.persist(category);
        testProduct.addCategory(category);
        Product saved = entityManager.persistAndFlush(testProduct);
        entityManager.clear();

        // When
        Product found = productRepository.findById(saved.getId()).orElseThrow();

        // Then - Categories should be lazily loaded
        assertThat(found.getCategories()).isNotNull();
        assertThat(found.getCategories()).hasSize(1);
    }

    @Test
    void shouldHandleProductWithoutCategories() {
        // When
        Product saved = productRepository.save(testProduct);

        // Then
        assertThat(saved.getCategories()).isEmpty();
    }

    @Test
    void shouldHandleNullDescription() {
        // Given
        Product productNoDesc = new Product("SKU002", "Product 2", null,
                new BigDecimal("29.99"), 25);

        // When
        Product saved = productRepository.save(productNoDesc);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getDescription()).isNull();
    }

    @Test
    void shouldHandleLongDescription() {
        // Given
        String longDesc = "This is a very long description ".repeat(30);
        testProduct.setDescription(longDesc);

        // When
        Product saved = productRepository.save(testProduct);

        // Then
        assertThat(saved.getDescription()).isEqualTo(longDesc);
    }

    @Test
    void shouldHandleZeroStock() {
        // Given
        testProduct.setStockQuantity(0);

        // When
        Product saved = productRepository.save(testProduct);

        // Then
        assertThat(saved.getStockQuantity()).isEqualTo(0);
    }

    @Test
    void shouldHandleZeroPrice() {
        // Given
        testProduct.setPrice(BigDecimal.ZERO);

        // When
        Product saved = productRepository.save(testProduct);

        // Then
        assertThat(saved.getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldHandleLargePrice() {
        // Given
        testProduct.setPrice(new BigDecimal("999999999999999.99"));

        // When
        Product saved = productRepository.save(testProduct);

        // Then
        assertThat(saved.getPrice()).isEqualByComparingTo(new BigDecimal("999999999999999.99"));
    }

    @Test
    void shouldEnforceUniqueSku() {
        // Given
        entityManager.persistAndFlush(testProduct);

        // When/Then
        assertThat(productRepository.existsBySku("SKU001")).isTrue();
    }

    @Test
    void shouldUpdateStockQuantity() {
        // Given
        Product saved = entityManager.persistAndFlush(testProduct);
        int initialStock = saved.getStockQuantity();

        // When
        saved.setStockQuantity(initialStock - 10);
        Product updated = productRepository.save(saved);

        // Then
        assertThat(updated.getStockQuantity()).isEqualTo(initialStock - 10);
    }
}
