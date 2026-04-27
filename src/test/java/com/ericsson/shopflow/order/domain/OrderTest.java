package com.ericsson.shopflow.order.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Order domain model — no Spring context needed.
 */
class OrderTest {

    @Nested
    @DisplayName("Order Builder defaults")
    class BuilderDefaults {

        @Test
        @DisplayName("should default status to PENDING")
        void shouldDefaultStatusToPending() {
            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(0)
                    .paymentMethod("WALLET")
                    .build();

            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        }

        @Test
        @DisplayName("should default currency to NGN")
        void shouldDefaultCurrencyToNGN() {
            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(0)
                    .paymentMethod("WALLET")
                    .build();

            assertThat(order.getCurrency()).isEqualTo("NGN");
        }

        @Test
        @DisplayName("should initialize items list as empty")
        void shouldInitializeItemsAsEmpty() {
            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(0)
                    .paymentMethod("WALLET")
                    .build();

            assertThat(order.getItems()).isNotNull().isEmpty();
        }
    }

    @Nested
    @DisplayName("addItem()")
    class AddItem {

        @Test
        @DisplayName("should add item and set bidirectional reference")
        void shouldAddItemAndSetBackReference() {
            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(0)
                    .paymentMethod("WALLET")
                    .build();

            OrderItem item = OrderItem.builder()
                    .productId(UUID.randomUUID())
                    .qty(2)
                    .unitPrice(45000)
                    .build();

            order.addItem(item);

            assertThat(order.getItems()).hasSize(1);
            assertThat(item.getOrder()).isSameAs(order);
        }
    }

    @Nested
    @DisplayName("recalculateTotal()")
    class RecalculateTotal {

        @Test
        @DisplayName("should sum item totals correctly")
        void shouldSumItemTotals() {
            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(0)
                    .paymentMethod("WALLET")
                    .build();

            order.addItem(OrderItem.builder()
                    .productId(UUID.randomUUID())
                    .qty(2)
                    .unitPrice(45000)
                    .build());

            order.addItem(OrderItem.builder()
                    .productId(UUID.randomUUID())
                    .qty(1)
                    .unitPrice(30000)
                    .build());

            order.recalculateTotal();

            // 2 * 45000 + 1 * 30000 = 120000
            assertThat(order.getTotalAmount()).isEqualTo(120_000L);
        }

        @Test
        @DisplayName("should return zero for no items")
        void shouldReturnZeroForNoItems() {
            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(99)
                    .paymentMethod("WALLET")
                    .build();

            order.recalculateTotal();

            assertThat(order.getTotalAmount()).isZero();
        }
    }

    @Nested
    @DisplayName("Shipping Address")
    class ShippingAddressTests {

        @Test
        @DisplayName("should store and retrieve shipping address map")
        void shouldStoreShippingAddress() {
            Map<String, String> address = Map.of(
                    "street", "10 Broad Street",
                    "city", "Lagos",
                    "state", "Lagos",
                    "country", "NG"
            );

            Order order = Order.builder()
                    .buyerId(UUID.randomUUID())
                    .totalAmount(0)
                    .paymentMethod("WALLET")
                    .shippingAddress(address)
                    .build();

            assertThat(order.getShippingAddress())
                    .containsEntry("street", "10 Broad Street")
                    .containsEntry("city", "Lagos")
                    .containsEntry("country", "NG");
        }
    }
}
