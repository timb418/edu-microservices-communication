package com.example.ecommerce.payment.messaging;

import java.math.BigDecimal;
import java.time.Instant;

/** Consumed from Kafka topic "order.placed". Published by order-service (Task 2). */
public class OrderPlacedEvent {
    private String orderId;
    private String productId;
    private int quantity;
    private BigDecimal amount;
    private String userId;
    private Instant occurredAt;

    public OrderPlacedEvent() {}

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
