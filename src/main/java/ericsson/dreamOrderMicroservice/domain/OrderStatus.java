package ericsson.dreamOrderMicroservice.domain;

/**
 * State machine for order lifecycle.
 *
 * <pre>
 * PENDING   → RESERVED   (inventory reserved)
 * RESERVED  → CONFIRMED  (PAYMENT_COMPLETED)
 * RESERVED  → FAILED     (PAYMENT_FAILED)
 * PENDING   → CANCELLED  (buyer cancels before reservation)
 * RESERVED  → CANCELLED  (buyer cancels within 1hr window; releases stock + refunds)
 * CONFIRMED → CANCELLED  (admin only; triggers refund flow)
 * </pre>
 */
public enum OrderStatus {
    PENDING,
    RESERVED,
    CONFIRMED,
    CANCELLED,
    FAILED
}
