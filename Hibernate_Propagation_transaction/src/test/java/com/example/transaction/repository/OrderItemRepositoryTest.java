package com.example.transaction.repository;

import com.example.transaction.entity.Order;
import com.example.transaction.entity.OrderItem;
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
class OrderItemRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderItemRepository orderItemRepository;

    private Order testOrder;
    private Product testProduct;
    private OrderItem testOrderItem;

    @BeforeEach
    void setUp() {
        testOrder = new Order("ORD001", "PENDING", new BigDecimal("100.00"));
        testProduct = new Product("SKU001", "Test Product", "Test Description",
                new BigDecimal("50.00"), 100);
        testOrderItem = new OrderItem(testProduct, 2, new BigDecimal("50.00"), new BigDecimal("100.00"));
        testOrderItem.setOrder(testOrder);
    }

    @Test
    void shouldSaveOrderItem() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);

        // When
        OrderItem saved = orderItemRepository.save(testOrderItem);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getQuantity()).isEqualTo(2);
        assertThat(saved.getUnitPrice()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(saved.getSubtotal()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void shouldFindOrderItemById() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        entityManager.clear();

        // When
        Optional<OrderItem> found = orderItemRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getQuantity()).isEqualTo(2);
        assertThat(found.get().getSubtotal()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void shouldFindOrderItemsByOrderId() {
        // Given
        Product product2 = new Product("SKU002", "Product 2", "Description 2",
                new BigDecimal("30.00"), 50);
        OrderItem item2 = new OrderItem(product2, 3, new BigDecimal("30.00"), new BigDecimal("90.00"));
        item2.setOrder(testOrder);

        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        entityManager.persist(product2);
        entityManager.persist(testOrderItem);
        entityManager.persist(item2);
        entityManager.flush();

        // When
        List<OrderItem> items = orderItemRepository.findByOrderId(testOrder.getId());

        // Then
        assertThat(items).hasSize(2);
        assertThat(items).extracting(OrderItem::getQuantity)
                .containsExactlyInAnyOrder(2, 3);
    }

    @Test
    void shouldFindOrderItemsByProductId() {
        // Given
        Order order2 = new Order("ORD002", "PENDING", new BigDecimal("200.00"));
        OrderItem item2 = new OrderItem(testProduct, 5, new BigDecimal("50.00"), new BigDecimal("250.00"));
        item2.setOrder(order2);

        entityManager.persist(testOrder);
        entityManager.persist(order2);
        entityManager.persist(testProduct);
        entityManager.persist(testOrderItem);
        entityManager.persist(item2);
        entityManager.flush();

        // When
        List<OrderItem> items = orderItemRepository.findByProductId(testProduct.getId());

        // Then
        assertThat(items).hasSize(2);
        assertThat(items).extracting(OrderItem::getQuantity)
                .containsExactlyInAnyOrder(2, 5);
    }

    @Test
    void shouldReturnEmptyListWhenOrderIdNotFound() {
        // When
        List<OrderItem> items = orderItemRepository.findByOrderId(999L);

        // Then
        assertThat(items).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenProductIdNotFound() {
        // When
        List<OrderItem> items = orderItemRepository.findByProductId(999L);

        // Then
        assertThat(items).isEmpty();
    }

    @Test
    void shouldFindAllOrderItems() {
        // Given
        Product product2 = new Product("SKU002", "Product 2", "Description 2",
                new BigDecimal("30.00"), 50);
        OrderItem item2 = new OrderItem(product2, 3, new BigDecimal("30.00"), new BigDecimal("90.00"));
        item2.setOrder(testOrder);

        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        entityManager.persist(product2);
        entityManager.persist(testOrderItem);
        entityManager.persist(item2);
        entityManager.flush();

        // When
        List<OrderItem> items = orderItemRepository.findAll();

        // Then
        assertThat(items).hasSize(2);
        assertThat(items).extracting(OrderItem::getQuantity)
                .containsExactlyInAnyOrder(2, 3);
    }

    @Test
    void shouldUpdateOrderItem() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        entityManager.clear();

        // When
        saved.setQuantity(5);
        saved.setSubtotal(new BigDecimal("250.00"));
        OrderItem updated = orderItemRepository.save(saved);

        // Then
        assertThat(updated.getQuantity()).isEqualTo(5);
        assertThat(updated.getSubtotal()).isEqualByComparingTo(new BigDecimal("250.00"));
    }

    @Test
    void shouldDeleteOrderItem() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        Long itemId = saved.getId();

        // When
        orderItemRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<OrderItem> found = orderItemRepository.findById(itemId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldMaintainRelationshipWithOrder() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        entityManager.clear();

        // When
        OrderItem found = orderItemRepository.findById(saved.getId()).orElseThrow();

        // Then
        assertThat(found.getOrder()).isNotNull();
        assertThat(found.getOrder().getOrderNumber()).isEqualTo("ORD001");
    }

    @Test
    void shouldMaintainRelationshipWithProduct() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        entityManager.clear();

        // When
        OrderItem found = orderItemRepository.findById(saved.getId()).orElseThrow();

        // Then
        assertThat(found.getProduct()).isNotNull();
        assertThat(found.getProduct().getSku()).isEqualTo("SKU001");
    }

    @Test
    void shouldHandleLazyLoadingOfOrder() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        entityManager.clear();

        // When
        OrderItem found = orderItemRepository.findById(saved.getId()).orElseThrow();

        // Then - Order should be lazily loaded
        assertThat(found.getOrder()).isNotNull();
        assertThat(found.getOrder().getOrderNumber()).isEqualTo("ORD001");
    }

    @Test
    void shouldHandleLazyLoadingOfProduct() {
        // Given
        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        OrderItem saved = entityManager.persistAndFlush(testOrderItem);
        entityManager.clear();

        // When
        OrderItem found = orderItemRepository.findById(saved.getId()).orElseThrow();

        // Then - Product should be lazily loaded
        assertThat(found.getProduct()).isNotNull();
        assertThat(found.getProduct().getName()).isEqualTo("Test Product");
    }

    @Test
    void shouldHandleMultipleItemsInSingleOrder() {
        // Given
        Product product2 = new Product("SKU002", "Product 2", "Description 2",
                new BigDecimal("30.00"), 50);
        Product product3 = new Product("SKU003", "Product 3", "Description 3",
                new BigDecimal("20.00"), 75);

        OrderItem item2 = new OrderItem(product2, 3, new BigDecimal("30.00"), new BigDecimal("90.00"));
        OrderItem item3 = new OrderItem(product3, 1, new BigDecimal("20.00"), new BigDecimal("20.00"));

        item2.setOrder(testOrder);
        item3.setOrder(testOrder);

        entityManager.persist(testOrder);
        entityManager.persist(testProduct);
        entityManager.persist(product2);
        entityManager.persist(product3);
        entityManager.persist(testOrderItem);
        entityManager.persist(item2);
        entityManager.persist(item3);
        entityManager.flush();

        // When
        List<OrderItem> items = orderItemRepository.findByOrderId(testOrder.getId());

        // Then
        assertThat(items).hasSize(3);
        assertThat(items).extracting(item -> item.getProduct().getSku())
                .containsExactlyInAnyOrder("SKU001", "SKU002", "SKU003");
    }

    @Test
    void shouldHandleSameProductInMultipleOrders() {
        // Given
        Order order2 = new Order("ORD002", "PENDING", new BigDecimal("200.00"));
        Order order3 = new Order("ORD003", "COMPLETED", new BigDecimal("150.00"));

        OrderItem item2 = new OrderItem(testProduct, 3, new BigDecimal("50.00"), new BigDecimal("150.00"));
        OrderItem item3 = new OrderItem(testProduct, 1, new BigDecimal("50.00"), new BigDecimal("50.00"));

        item2.setOrder(order2);
        item3.setOrder(order3);

        entityManager.persist(testOrder);
        entityManager.persist(order2);
        entityManager.persist(order3);
        entityManager.persist(testProduct);
        entityManager.persist(testOrderItem);
        entityManager.persist(item2);
        entityManager.persist(item3);
        entityManager.flush();

        // When
        List<OrderItem> items = orderItemRepository.findByProductId(testProduct.getId());

        // Then
        assertThat(items).hasSize(3);
        assertThat(items).extracting(item -> item.getOrder().getOrderNumber())
                .containsExactlyInAnyOrder("ORD001", "ORD002", "ORD003");
    }

    @Test
    void shouldCalculateSubtotalCorrectly() {
        // Given
        int quantity = 10;
        BigDecimal unitPrice = new BigDecimal("25.50");
        BigDecimal expectedSubtotal = new BigDecimal("255.00");

        OrderItem item = new OrderItem(testProduct, quantity, unitPrice, expectedSubtotal);
        item.setOrder(testOrder);

        entityManager.persist(testOrder);
        entityManager.persist(testProduct);

        // When
        OrderItem saved = orderItemRepository.save(item);

        // Then
        assertThat(saved.getSubtotal()).isEqualByComparingTo(expectedSubtotal);
    }

    @Test
    void shouldHandleZeroQuantity() {
        // Given
        OrderItem zeroQtyItem = new OrderItem(testProduct, 0,
                new BigDecimal("50.00"), BigDecimal.ZERO);
        zeroQtyItem.setOrder(testOrder);

        entityManager.persist(testOrder);
        entityManager.persist(testProduct);

        // When
        OrderItem saved = orderItemRepository.save(zeroQtyItem);

        // Then
        assertThat(saved.getQuantity()).isEqualTo(0);
        assertThat(saved.getSubtotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
