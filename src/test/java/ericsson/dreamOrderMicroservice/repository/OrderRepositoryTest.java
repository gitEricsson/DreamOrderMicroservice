package ericsson.dreamOrderMicroservice.repository;

import ericsson.dreamOrderMicroservice.domain.Order;
import ericsson.dreamOrderMicroservice.domain.OrderItem;
import ericsson.dreamOrderMicroservice.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    private UUID buyerId;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        buyerId = UUID.randomUUID();
    }

    private Order createOrder(UUID buyer, OrderStatus status, String idempotencyKey) {
        Order order = Order.builder()
                .buyerId(buyer)
                .status(status)
                .totalAmount(90_000L)
                .paymentMethod("WALLET")
                .shippingAddress(Map.of("city", "Lagos", "country", "NG"))
                .idempotencyKey(idempotencyKey)
                .build();

        order.addItem(OrderItem.builder()
                .productId(UUID.randomUUID())
                .qty(2)
                .unitPrice(45_000L)
                .build());

        return orderRepository.save(order);
    }

    @Nested
    @DisplayName("findByBuyerIdOrderByCreatedAtDesc")
    class FindByBuyer {

        @Test
        @DisplayName("should return only orders for the given buyer, newest first")
        void shouldReturnBuyerOrders() {
            UUID otherBuyer = UUID.randomUUID();
            createOrder(buyerId, OrderStatus.PENDING, "key-1");
            createOrder(buyerId, OrderStatus.CONFIRMED, "key-2");
            createOrder(otherBuyer, OrderStatus.PENDING, "key-3");

            List<Order> orders = orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);

            assertThat(orders).hasSize(2);
            assertThat(orders).allMatch(o -> o.getBuyerId().equals(buyerId));
        }

        @Test
        @DisplayName("should return empty list when buyer has no orders")
        void shouldReturnEmptyForUnknownBuyer() {
            List<Order> orders = orderRepository.findByBuyerIdOrderByCreatedAtDesc(UUID.randomUUID());

            assertThat(orders).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByIdempotencyKey")
    class FindByIdempotencyKey {

        @Test
        @DisplayName("should find order by idempotency key")
        void shouldFindByKey() {
            Order saved = createOrder(buyerId, OrderStatus.PENDING, "idem-abc");

            Optional<Order> found = orderRepository.findByIdempotencyKey("idem-abc");

            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo(saved.getId());
        }

        @Test
        @DisplayName("should return empty for unknown idempotency key")
        void shouldReturnEmptyForUnknownKey() {
            Optional<Order> found = orderRepository.findByIdempotencyKey("nonexistent");

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByStatus")
    class FindByStatus {

        @Test
        @DisplayName("should filter orders by status")
        void shouldFilterByStatus() {
            createOrder(buyerId, OrderStatus.PENDING, "s-1");
            createOrder(buyerId, OrderStatus.CONFIRMED, "s-2");
            createOrder(buyerId, OrderStatus.CONFIRMED, "s-3");

            List<Order> confirmed = orderRepository.findByStatus(OrderStatus.CONFIRMED);

            assertThat(confirmed).hasSize(2);
            assertThat(confirmed).allMatch(o -> o.getStatus() == OrderStatus.CONFIRMED);
        }
    }

    @Nested
    @DisplayName("Cascade persistence")
    class CascadePersistence {

        @Test
        @DisplayName("should persist order items alongside order")
        void shouldCascadeSaveItems() {
            Order saved = createOrder(buyerId, OrderStatus.PENDING, "cascade-1");

            Order fetched = orderRepository.findById(saved.getId()).orElseThrow();

            assertThat(fetched.getItems()).hasSize(1);
            assertThat(fetched.getItems().getFirst().getUnitPrice()).isEqualTo(45_000L);
        }
    }
}
