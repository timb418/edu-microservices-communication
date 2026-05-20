package com.example.ecommerce.order.service;

import com.example.ecommerce.order.entity.OrderStatus;
import com.example.ecommerce.order.messaging.KafkaTopics;
import com.example.ecommerce.order.messaging.PaymentCompletedEvent;
import com.example.ecommerce.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Consumes payment.completed events from Kafka and updates the Order's status.
 *
 * This closes the feedback loop: order-service publishes order.placed (Task 2),
 * payment-service processes it (Task 3), and order-service now hears the result.
 *
 * ─────────────────────────────────────────────
 * TASK 5 — Implement payment feedback consumer
 * ─────────────────────────────────────────────
 * File: order-service/.../service/PaymentEventConsumer.java
 *
 * Step 5a: Add @KafkaListener annotation to onPaymentCompleted():
 *
 *     @KafkaListener(
 *         topics = KafkaTopics.PAYMENT_COMPLETED,
 *         groupId = "order-service-payment-consumer"
 *     )
 *
 *   Important: use a DIFFERENT groupId than payment-service — each consumer group
 *   receives its own copy of every message.
 *
 * Step 5b: Extract the orderId from the event:
 *
 *     String orderId = event.getOrderId();
 *
 * Step 5c: Load the Order from the database:
 *
 *     orderRepository.findById(orderId)  // returns Optional<Order>
 *
 * Step 5d: Update the order status based on payment result:
 *
 *     order.setStatus(event.isSuccess() ? OrderStatus.PAYMENT_CONFIRMED : OrderStatus.PAYMENT_FAILED);
 *     order.setUpdatedAt(Instant.now());
 *     orderRepository.save(order);
 *
 * Step 5e: Handle "order not found" gracefully (log a warning, do NOT throw):
 *
 *     if (order is not present) {
 *         log.warn("Received payment event for unknown order: {}", orderId);
 *         return;
 *     }
 *
 * When done: after placing an order, wait ~3 seconds, then GET /api/orders/{id}.
 * Status should change from PENDING → PAYMENT_CONFIRMED.
 * Run ./verify.sh to see automated check.
 */
@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final OrderRepository orderRepository;

    public PaymentEventConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Receive payment result and update the corresponding order's status.
     *
     * @param event deserialized from Kafka JSON by Spring Kafka's JsonDeserializer
     */
    // ── TODO Task 5a: add @KafkaListener annotation here ─────────────────────
    // @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "order-service-payment-consumer")
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        // ── TODO Task 5b ──────────────────────────────────────────────────────
        // String orderId = event.getOrderId();
        // log.info("Received payment.completed for order {}: success={}", orderId, event.isSuccess());

        // ── TODO Task 5c ──────────────────────────────────────────────────────
        // orderRepository.findById(orderId).ifPresentOrElse(
        //     order -> {
        //         ── TODO Task 5d ──────────────────────────────────────────────
        //         order.setStatus(event.isSuccess()
        //             ? OrderStatus.PAYMENT_CONFIRMED
        //             : OrderStatus.PAYMENT_FAILED);
        //         order.setUpdatedAt(Instant.now());
        //         orderRepository.save(order);
        //         log.info("Order {} status updated to {}", orderId, order.getStatus());
        //     },
        //     ── TODO Task 5e ──────────────────────────────────────────────────
        //     () -> log.warn("payment.completed received for unknown order: {}", orderId)
        // );

        log.warn("TODO Task 5 not implemented — payment.completed event ignored for order {}",
            event != null ? event.getOrderId() : "null");
    }
}
