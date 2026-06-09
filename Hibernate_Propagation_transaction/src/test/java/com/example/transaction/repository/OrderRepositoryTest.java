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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        testOrder = new Order("ORD001", "PENDING", new BigDecimal("100.00"));
    }

    @Test
    void shouldSaveOrder() {
        // When
        Order saved = orderRepository.save(testOrder);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getOrderNumber()).isEqualTo("ORD001");
        assertThat(saved.getStatus()).isEqualTo("PENDING");
        assertThat(saved.getTotalAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(saved.getOrderDate()).isNotNull();
    }

    @Test
    void shouldFindOrderById() {
        // Given
        Order saved = entityManager.persistAndFlush(testOrder);
        entityManager.clear();

        // When
        Optional<Order> found = orderRepository.findById(saved.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getOrderNumber()).isEqualTo("ORD001");
        assertThat(found.get().getStatus()).isEqualTo("PENDING");
    }

    @Test
    void shouldFindOrderByOrderNumber() {
        // Given
        entityManager.persistAndFlush(testOrder);
        entityManager.clear();

        // When
        Optional<Order> found = orderRepository.findByOrderNumber("ORD001");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo("PENDING");
        assertThat(found.get().getTotalAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void shouldReturnEmptyWhenOrderNumberNotFound() {
        // When
        Optional<Order> found = orderRepository.findByOrderNumber("NONEXISTENT");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindOrdersByStatus() {
        // Given
        Order order2 = new Order("ORD002", "PENDING", new BigDecimal("200.00"));
        Order order3 = new Order("ORD003", "COMPLETED", new BigDecimal("300.00"));

        entityManager.persist(testOrder);
        entityManager.persist(order2);
        entityManager.persist(order3);
        entityManager.flush();

        // When
        List<Order> pendingOrders = orderRepository.findByStatus("PENDING");

        // Then
        assertThat(pendingOrders).hasSize(2);
        assertThat(pendingOrders).extracting(Order::getStatus)
                .containsOnly("PENDING");
        assertThat(pendingOrders).extracting(Order::getOrderNumber)
                .containsExactlyInAnyOrder("ORD001", "ORD002");
    }

    @Test
    void shouldFindOrdersByStatusOrderedByDate() {
        // Given
        Order order1 = new Order("ORD001", "PENDING", new BigDecimal("100.00"));
        order1.setOrderDate(LocalDateTime.now().minusDays(3));

        Order order2 = new Order("ORD002", "PENDING", new BigDecimal("200.00"));
        order2.setOrderDate(LocalDateTime.now().minusDays(1));

        Order order3 = new Order("ORD003", "PENDING", new BigDecimal("300.00"));
        order3.setOrderDate(LocalDateTime.now());

        entityManager.persist(order1);
        entityManager.persist(order2);
        entityManager.persist(order3);
        entityManager.flush();

        // When
        List<Order> orders = orderRepository.findByStatusOrderByOrderDateDesc("PENDING");

        // Then
        assertThat(orders).hasSize(3);
        assertThat(orders.get(0).getOrderNumber()).isEqualTo("ORD003");
        assertThat(orders.get(1).getOrderNumber()).isEqualTo("ORD002");
        assertThat(orders.get(2).getOrderNumber()).isEqualTo("ORD001");
    }

    @Test
    void shouldReturnEmptyListWhenStatusNotFound() {
        // When
        List<Order> orders = orderRepository.findByStatus("NONEXISTENT");

        // Then
        assertThat(orders).isEmpty();
    }

    @Test
    void shouldFindAllOrders() {
        // Given
        Order order2 = new Order("ORD002", "COMPLETED", new BigDecimal("200.00"));
        entityManager.persist(testOrder);
        entityManager.persist(order2);
        entityManager.flush();

        // When
        List<Order> orders = orderRepository.findAll();

        // Then
        assertThat(orders).hasSize(2);
        assertThat(orders).extracting(Order::getOrderNumber)
                .containsExactlyInAnyOrder("ORD001", "ORD002");
    }

    @Test
    void shouldUpdateOrder() {
        // Given
        Order saved = entityManager.persistAndFlush(testOrder);
        entityManager.clear();

        // When
        saved.setStatus("COMPLETED");
        saved.setTotalAmount(new BigDecimal("150.00"));
        Order updated = orderRepository.save(saved);

        // Then
        assertThat(updated.getStatus()).isEqualTo("COMPLETED");
        assertThat(updated.getTotalAmount()).isEqualByComparingTo(new BigDecimal("150.00"));
    }

    @Test
    void shouldDeleteOrder() {
        // Given
        Order saved = entityManager.persistAndFlush(testOrder);
        Long orderId = saved.getId();

        // When
        orderRepository.delete(saved);
        entityManager.flush();

        // Then
        Optional<Order> found = orderRepository.findById(orderId);
        assertThat(found).isEmpty();
    }

    @Test
    void shouldCascadeSaveOrderItems() {
        // Given
        Product product = new Product("SKU001", "Test Product", "Description",
                new BigDecimal("50.00"), 100);
        entityManager.persist(product);

        OrderItem item1 = new OrderItem(product, 2, new BigDecimal("50.00"), new BigDecimal("100.00"));
        testOrder.addOrderItem(item1);

        // When
        Order saved = orderRepository.save(testOrder);
        entityManager.flush();
        entityManager.clear();

        // Then
        Order found = orderRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getOrderItems()).hasSize(1);
        assertThat(found.getOrderItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldCascadeDeleteOrderItems() {
        // Given
        Product product = new Product("SKU001", "Test Product", "Description",
                new BigDecimal("50.00"), 100);
        entityManager.persist(product);

        OrderItem item1 = new OrderItem(product, 2, new BigDecimal("50.00"), new BigDecimal("100.00"));
        testOrder.addOrderItem(item1);

        Order saved = orderRepository.save(testOrder);
        entityManager.flush();
        Long itemId = saved.getOrderItems().get(0).getId();

        // When
        orderRepository.delete(saved);
        entityManager.flush();

        // Then
        OrderItem foundItem = entityManager.find(OrderItem.class, itemId);
        assertThat(foundItem).isNull();
    }

    @Test
    void shouldHandleOrphanRemovalOfOrderItems() {
        // Given
        Product product = new Product("SKU001", "Test Product", "Description",
                new BigDecimal("50.00"), 100);
        entityManager.persist(product);

        OrderItem item1 = new OrderItem(product, 2, new BigDecimal("50.00"), new BigDecimal("100.00"));
        testOrder.addOrderItem(item1);

        Order saved = orderRepository.save(testOrder);
        entityManager.flush();
        Long itemId = saved.getOrderItems().get(0).getId();

        // When - Remove item from order
        saved.getOrderItems().clear();
        orderRepository.save(saved);
        entityManager.flush();
        entityManager.clear();

        // Then - Item should be deleted due to orphan removal
        OrderItem foundItem = entityManager.find(OrderItem.class, itemId);
        assertThat(foundItem).isNull();
    }

    @Test
    void shouldMaintainBidirectionalRelationshipWithItems() {
        // Given
        Product product = new Product("SKU001", "Test Product", "Description",
                new BigDecimal("50.00"), 100);
        entityManager.persist(product);

        OrderItem item1 = new OrderItem(product, 2, new BigDecimal("50.00"), new BigDecimal("100.00"));
        testOrder.addOrderItem(item1);

        // When
        Order saved = orderRepository.save(testOrder);
        entityManager.flush();
        entityManager.clear();

        // Then
        Order found = orderRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getOrderItems().get(0).getOrder()).isNotNull();
        assertThat(found.getOrderItems().get(0).getOrder().getId()).isEqualTo(saved.getId());
    }

    @Test
    void shouldHandleLazyLoadingOfOrderItems() {
        // Given
        Product product = new Product("SKU001", "Test Product", "Description",
                new BigDecimal("50.00"), 100);
        entityManager.persist(product);

        OrderItem item1 = new OrderItem(product, 2, new BigDecimal("50.00"), new BigDecimal("100.00"));
        testOrder.addOrderItem(item1);

        Order saved = entityManager.persistAndFlush(testOrder);
        entityManager.clear();

        // When
        Order found = orderRepository.findById(saved.getId()).orElseThrow();

        // Then - OrderItems should be lazily loaded
        assertThat(found.getOrderItems()).isNotNull();
        assertThat(found.getOrderItems()).hasSize(1);
    }

    @Test
    void shouldAutoSetOrderDate() {
        // Given
        LocalDateTime beforeSave = LocalDateTime.now().minusSeconds(1);

        // When
        Order saved = orderRepository.save(testOrder);
        LocalDateTime afterSave = LocalDateTime.now().plusSeconds(1);

        // Then
        assertThat(saved.getOrderDate()).isNotNull();
        assertThat(saved.getOrderDate()).isAfter(beforeSave);
        assertThat(saved.getOrderDate()).isBefore(afterSave);
    }

    @Test
    void shouldHandleMultipleOrderStatuses() {
        // Given
        Order pending = new Order("ORD001", "PENDING", new BigDecimal("100.00"));
        Order processing = new Order("ORD002", "PROCESSING", new BigDecimal("200.00"));
        Order completed = new Order("ORD003", "COMPLETED", new BigDecimal("300.00"));
        Order cancelled = new Order("ORD004", "CANCELLED", new BigDecimal("150.00"));

        entityManager.persist(pending);
        entityManager.persist(processing);
        entityManager.persist(completed);
        entityManager.persist(cancelled);
        entityManager.flush();

        // When
        List<Order> allOrders = orderRepository.findAll();

        // Then
        assertThat(allOrders).hasSize(4);
        assertThat(allOrders).extracting(Order::getStatus)
                .containsExactlyInAnyOrder("PENDING", "PROCESSING", "COMPLETED", "CANCELLED");
    }
}
