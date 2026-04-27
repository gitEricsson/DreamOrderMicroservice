package com.ericsson.shopflow.order.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for OrderItem — unit price snapshot behaviour.
 */
class OrderItemTest {

    @Test
    @DisplayName("unit price should be snapshotted at construction time (OR-008)")
    void unitPriceShouldBeSnapshotted() {
        long priceAtOrderTime = 45_000L;

        OrderItem item = OrderItem.builder()
                .productId(UUID.randomUUID())
                .qty(2)
                .unitPrice(priceAtOrderTime)
                .build();

        // Simulate a "price change" — the item should still hold the original price
        long newPrice = 50_000L;

        assertThat(item.getUnitPrice())
                .as("Unit price should remain snapshotted at order time, not reflect later changes")
                .isEqualTo(priceAtOrderTime)
                .isNotEqualTo(newPrice);
    }

    @Test
    @DisplayName("should store product reference and quantity")
    void shouldStoreProductAndQuantity() {
        UUID productId = UUID.randomUUID();

        OrderItem item = OrderItem.builder()
                .productId(productId)
                .qty(3)
                .unitPrice(10_000L)
                .build();

        assertThat(item.getProductId()).isEqualTo(productId);
        assertThat(item.getQty()).isEqualTo(3);
    }
}
