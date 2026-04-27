package com.ericsson.shopflow.order.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for OrderStatus enum — validates all expected states exist.
 */
class OrderStatusTest {

    @Test
    @DisplayName("should contain all five lifecycle states")
    void shouldContainAllStates() {
        OrderStatus[] values = OrderStatus.values();

        assertThat(values).containsExactlyInAnyOrder(
                OrderStatus.PENDING,
                OrderStatus.RESERVED,
                OrderStatus.CONFIRMED,
                OrderStatus.CANCELLED,
                OrderStatus.FAILED
        );
    }

    @Test
    @DisplayName("should parse status from string")
    void shouldParseFromString() {
        assertThat(OrderStatus.valueOf("PENDING")).isEqualTo(OrderStatus.PENDING);
        assertThat(OrderStatus.valueOf("RESERVED")).isEqualTo(OrderStatus.RESERVED);
        assertThat(OrderStatus.valueOf("CONFIRMED")).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(OrderStatus.valueOf("CANCELLED")).isEqualTo(OrderStatus.CANCELLED);
        assertThat(OrderStatus.valueOf("FAILED")).isEqualTo(OrderStatus.FAILED);
    }
}
