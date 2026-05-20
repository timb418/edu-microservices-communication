package com.example.ecommerce.payment.messaging;

import com.example.ecommerce.payment.entity.Payment;
import com.example.ecommerce.payment.service.PaymentDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Consumes order.placed events from Kafka, processes payment, and publishes payment.completed.
 *
 * ─────────────────────────────────────────────
 * TASK 3 — Implement Kafka consumer + producer chain
 * ─────────────────────────────────────────────
 * File: payment-service/.../messaging/OrderEventConsumer.java
 *
 * Step 3a: Add @KafkaListener annotation to onOrderPlaced():
 *
 *     @KafkaListener(
 *         topics = KafkaTopics.ORDER_PLACED,
 *         groupId = "payment-service"
 *     )
 *
 * Step 3b: Call the domain service to process payment:
 *
 *     Payment payment = paymentDomainService.processPayment(
 *         event.getOrderId(),
 *         event.getAmount()
 *     );
 *
 *   paymentDomainService is pre-built — it always returns success and persists to SQLite.
 *
 * Step 3c: Build a PaymentCompletedEvent from the payment result:
 *
 *     PaymentCompletedEvent completedEvent = new PaymentCompletedEvent(
 *         event.getOrderId(),
 *         payment.getId(),
 *         payment.isSuccess(),
 *         payment.getFailureReason(),
 *         Instant.now()
 *     );
 *
 * Step 3d: Publish the result event:
 *
 *     paymentEventProducer.publishPaymentCompleted(completedEvent);
 *
 *   paymentEventProducer is pre-built — it sends to topic "payment.completed".
 *
 * When done:
 *   - Kafka UI should show messages in BOTH "order.placed" and "payment.completed" topics
 *   - order-service (Task 5) and notification-service (Task 4) consume "payment.completed"
 *
 * NOTE: If you restart payment-service after implementing Task 3, it will re-process
 * any unacknowledged messages from the beginning (auto-offset-reset: earliest).
 * This is normal for development — in production you'd use specific offsets.
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final PaymentDomainService paymentDomainService;
    private final PaymentEventProducer paymentEventProducer;

    public OrderEventConsumer(PaymentDomainService paymentDomainService,
                              PaymentEventProducer paymentEventProducer) {
        this.paymentDomainService = paymentDomainService;
        this.paymentEventProducer = paymentEventProducer;
    }

    /**
     * React to a new order by processing payment and publishing the result.
     *
     * @param event auto-deserialized from Kafka JSON by Spring Kafka's JsonDeserializer
     */
    // ── TODO Task 3a: add @KafkaListener annotation here ─────────────────────
    // @KafkaListener(topics = KafkaTopics.ORDER_PLACED, groupId = "payment-service")
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("Received order.placed event for order {} — but @KafkaListener not yet added (TODO Task 3a)",
            event != null ? event.getOrderId() : "null");

        // ── TODO Task 3b ──────────────────────────────────────────────────────
        // Payment payment = paymentDomainService.processPayment(
        //     event.getOrderId(), event.getAmount());

        // ── TODO Task 3c ──────────────────────────────────────────────────────
        // PaymentCompletedEvent completedEvent = new PaymentCompletedEvent(
        //     event.getOrderId(),
        //     payment.getId(),
        //     payment.isSuccess(),
        //     payment.getFailureReason(),
        //     Instant.now()
        // );

        // ── TODO Task 3d ──────────────────────────────────────────────────────
        // paymentEventProducer.publishPaymentCompleted(completedEvent);
    }
}
