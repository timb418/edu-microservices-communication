package com.example.ecommerce.order.messaging;

import java.time.Instant;

/**
 * Event consumed from Kafka topic "payment.completed".
 * Published by: payment-service (Task 3).
 * Consumed by: order-service (Task 5), notification-service (Task 4).
 */
public class PaymentCompletedEvent {
    private String orderId;
    private String paymentId;
    private boolean success;
    private String failureReason;
    private Instant occurredAt;

    public PaymentCompletedEvent() {}

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
}
