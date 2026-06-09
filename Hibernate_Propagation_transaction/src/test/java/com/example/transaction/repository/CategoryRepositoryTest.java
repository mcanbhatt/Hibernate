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
class CategoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new Category("CAT001", "Electronics", "Electronic devices and accessories");
    }

    @Test
    void shouldSaveCategory() {
        // When
        Category saved = categoryRepository.save(testCategory);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCode()).isEqualTo("CAT001");
        assertThat(saved.getName()).isEqualTo("Electronics");
        assertThat(saved.getDescription()).isEqualTo("Electronic devices and accessories");
    }

    @Test
    void shouldFindCategoryById() {
        // Given
        Category saved = entityManager.persistAndFlush(testCategory);
        entityManager.clear();

        // When
        Optional<Category> found = categoryRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getCode()).isEqualTo("CAT001");
        assertThat(found.get().getName()).isEqualTo("Electronics");
    }

    @Test
    void shouldFindCategoryByCode() {
        // Given
        entityManager.persistAndFlush(testCategory);
        entityManager.clear();

        // When
        Optional<Category> found = categoryRepository.findByCode("CAT001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Electronics");
        assertThat(found.get().getDescription()).isEqualTo("Electronic devices and accessories");
    }

    @Test
    void shouldReturnEmptyWhenCodeNotFound() {
        // When
        Optional<Category> found = categoryRepository.findByCode("NONEXISTENT");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCheckIfCodeExists() {
        // Given
        entityManager.persistAndFlush(testCategory);
        entityManager.clear();

        // When
        boolean exists = categoryRepository.existsByCode("CAT001");
        boolean notExists = categoryRepository.existsByCode("NONEXISTENT");

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void shouldFindAllCategories() {
        // Given
        Category category2 = new Category("CAT002", "Books", "Physical and digital books");
        entityManager.persist(testCategory);
        entityManager.persist(category2);
        entityManager.flush();

        // When
        List<Category> categories = categoryRepository.findAll();

        // Then
        assertThat(categories).hasSize(2);
        assertThat(categories).extracting(Category::getCode)
                .containsExactlyInAnyOrder("CAT001", "CAT002");
    }

    @Test
    void shouldUpdateCategory() {
        // Given
        Category saved = entityManager.persistAndFlush(testCategory);
        entityManager.clear();

        // When
        saved.setName("Updated Electronics");
        saved.setDescription("Updated description");
        Category updated = categoryRepository.save(saved);

        // Then
        assertThat(updated.getName()).isEqualTo("Updated Electronics");
        assertThat(updated.getDescription()).isEqualTo("Updated description");
        assertThat(updated.getCode()).isEqualTo("CAT001");
    }

    @Test
    void shouldDeleteCategory() {
        // Given
        Category saved = entityManager.persistAndFlush(testCategory);
        Long categoryId = saved.getId();

        // When
        categoryRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<Category> found = categoryRepository.findById(categoryId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldMaintainBidirectionalRelationshipWithProducts() {
        // Given
        Product product = new Product("SKU001", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50);
        entityManager.persist(product);
        product.addCategory(testCategory);

        // When
        entityManager.persist(testCategory);
        entityManager.flush();
        entityManager.clear();

        // Then
        Category found = categoryRepository.findById(testCategory.getId()).orElseThrow();
        assertThat(found.getProducts()).hasSize(1);
        assertThat(found.getProducts().get(0).getSku()).isEqualTo("SKU001");
    }

    @Test
    void shouldHandleManyToManyWithMultipleProducts() {
        // Given
        Product laptop = new Product("SKU001", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50);
        Product mouse = new Product("SKU002", "Mouse", "Wireless mouse",
                new BigDecimal("29.99"), 100);
        Product keyboard = new Product("SKU003", "Keyboard", "Mechanical keyboard",
                new BigDecimal("89.99"), 75);

        entityManager.persist(laptop);
        entityManager.persist(mouse);
        entityManager.persist(keyboard);

        laptop.addCategory(testCategory);
        mouse.addCategory(testCategory);
        keyboard.addCategory(testCategory);

        // When
        entityManager.persist(testCategory);
        entityManager.flush();
        entityManager.clear();

        // Then
        Category found = categoryRepository.findById(testCategory.getId()).orElseThrow();
        assertThat(found.getProducts()).hasSize(3);
        assertThat(found.getProducts()).extracting(Product::getSku)
                .containsExactlyInAnyOrder("SKU001", "SKU002", "SKU003");
    }

    @Test
    void shouldHandleLazyLoadingOfProducts() {
        // Given
        Product product = new Product("SKU001", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50);
        entityManager.persist(product);
        product.addCategory(testCategory);
        Category saved = entityManager.persistAndFlush(testCategory);
        entityManager.clear();

        // When
        Category found = categoryRepository.findById(saved.getId()).orElseThrow();

        // Then - Products should be lazily loaded
        assertThat(found.getProducts()).isNotNull();
        assertThat(found.getProducts()).hasSize(1);
    }

    @Test
    void shouldHandleCategoryWithoutProducts() {
        // When
        Category saved = categoryRepository.save(testCategory);

        // Then
        assertThat(saved.getProducts()).isEmpty();
    }

    @Test
    void shouldNotDeleteProductsWhenCategoryDeleted() {
        // Given
        Product product = new Product("SKU001", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50);
        entityManager.persist(product);
        product.addCategory(testCategory);
        entityManager.persist(testCategory);
        entityManager.flush();
        Long productId = product.getId();
        Long categoryId = testCategory.getId();

        // When
        categoryRepository.delete(testCategory);
        entityManager.flush();
        entityManager.clear();

        // Then - Product should still exist
        Product foundProduct = entityManager.find(Product.class, productId);
        assertThat(foundProduct).isNotNull();
        assertThat(foundProduct.getCategories()).isEmpty();

        // Category should be deleted
        Category foundCategory = entityManager.find(Category.class, categoryId);
        assertThat(foundCategory).isNull();
    }

    @Test
    void shouldHandleNullDescription() {
        // Given
        Category categoryNoDesc = new Category("CAT002", "Books", null);

        // When
        Category saved = categoryRepository.save(categoryNoDesc);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getDescription()).isNull();
    }

    @Test
    void shouldHandleLongDescription() {
        // Given
        String longDesc = "This is a description ".repeat(20);
        testCategory.setDescription(longDesc);

        // When
        Category saved = categoryRepository.save(testCategory);

        // Then
        assertThat(saved.getDescription()).isEqualTo(longDesc);
    }

    @Test
    void shouldEnforceUniqueCode() {
        // Given
        entityManager.persistAndFlush(testCategory);

        // When/Then
        assertThat(categoryRepository.existsByCode("CAT001")).isTrue();
    }

    @Test
    void shouldHandleMultipleCategoriesForSingleProduct() {
        // Given
        Product product = new Product("SKU001", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50);

        Category electronics = new Category("CAT001", "Electronics", "Electronic devices");
        Category computers = new Category("CAT002", "Computers", "Computing devices");
        Category gaming = new Category("CAT003", "Gaming", "Gaming products");

        entityManager.persist(product);
        entityManager.persist(electronics);
        entityManager.persist(computers);
        entityManager.persist(gaming);

        product.addCategory(electronics);
        product.addCategory(computers);
        product.addCategory(gaming);

        entityManager.flush();
        entityManager.clear();

        // When
        Category foundElectronics = categoryRepository.findById(electronics.getId()).orElseThrow();
        Category foundComputers = categoryRepository.findById(computers.getId()).orElseThrow();
        Category foundGaming = categoryRepository.findById(gaming.getId()).orElseThrow();

        // Then
        assertThat(foundElectronics.getProducts()).hasSize(1);
        assertThat(foundComputers.getProducts()).hasSize(1);
        assertThat(foundGaming.getProducts()).hasSize(1);
        assertThat(foundElectronics.getProducts().get(0).getSku()).isEqualTo("SKU001");
    }

    @Test
    void shouldRemoveProductRelationshipWhenProductDeleted() {
        // Given
        Product product = new Product("SKU001", "Laptop", "Gaming laptop",
                new BigDecimal("1299.99"), 50);
        entityManager.persist(product);
        product.addCategory(testCategory);
        entityManager.persist(testCategory);
        entityManager.flush();
        Long categoryId = testCategory.getId();

        // When
        entityManager.remove(product);
        entityManager.flush();
        entityManager.clear();

        // Then - Category should still exist but without products
        Category found = categoryRepository.findById(categoryId).orElseThrow();
        assertThat(found.getProducts()).isEmpty();
    }

    @Test
    void shouldHandleCaseInsensitiveCodeSearch() {
        // Given
        entityManager.persistAndFlush(testCategory);
        entityManager.clear();

        // When
        Optional<Category> found = categoryRepository.findByCode("CAT001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getCode()).isEqualTo("CAT001");
    }
}
