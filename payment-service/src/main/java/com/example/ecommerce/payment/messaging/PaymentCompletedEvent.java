package com.example.ecommerce.payment.messaging;

import java.time.Instant;

/** Published to Kafka topic "payment.completed" after processing a payment. */
public class PaymentCompletedEvent {
    private String orderId;
    private String paymentId;
    private boolean success;
    private String failureReason;
    private Instant occurredAt;

    public PaymentCompletedEvent() {}

    public PaymentCompletedEvent(String orderId, String paymentId, boolean success,
                                  String failureReason, Instant occurredAt) {
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.success = success;
        this.failureReason = failureReason;
        this.occurredAt = occurredAt;
    }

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
