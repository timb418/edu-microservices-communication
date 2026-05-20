package com.example.ecommerce.order.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Event published to Kafka topic "order.placed" when an order is successfully created.
 * Consumed by: payment-service (Task 3), notification-service (Task 4).
 *
 * This class is duplicated across services intentionally — shared events modules
 * create tight coupling. Each service owns its own copy.
 */
public class OrderPlacedEvent {
    private String orderId;
    private String productId;
    private int quantity;
    private BigDecimal amount;
    private String userId;
    private Instant occurredAt;

    public OrderPlacedEvent() {}

    public OrderPlacedEvent(String orderId, String productId, int quantity,
                            BigDecimal amount, String userId, Instant occurredAt) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.amount = amount;
        this.userId = userId;
        this.occurredAt = occurredAt;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
}
