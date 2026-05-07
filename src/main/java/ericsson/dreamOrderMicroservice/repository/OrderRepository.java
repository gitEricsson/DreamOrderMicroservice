package ericsson.dreamOrderMicroservice.repository;

import ericsson.dreamOrderMicroservice.domain.Order;
import ericsson.dreamOrderMicroservice.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByBuyerIdOrderByCreatedAtDesc(UUID buyerId);

    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    List<Order> findByStatus(OrderStatus status);
}
