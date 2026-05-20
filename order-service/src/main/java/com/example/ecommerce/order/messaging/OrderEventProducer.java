package com.example.ecommerce.order.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes order events to Kafka.
 *
 * KafkaTemplate is auto-configured by Spring Kafka using settings in application.yml.
 * The template is typed to <String, OrderPlacedEvent> — key is the orderId (String),
 * value is the event (serialized to JSON by JsonSerializer).
 *
 * ─────────────────────────────────────────────
 * TASK 2 — Implement Kafka producer
 * ─────────────────────────────────────────────
 * File: order-service/.../messaging/OrderEventProducer.java
 *
 * Step 2a: Send the event to Kafka using kafkaTemplate.send():
 *
 *     kafkaTemplate.send(KafkaTopics.ORDER_PLACED, event.getOrderId(), event);
 *
 *   - First arg: topic name (use the constant, not a string literal)
 *   - Second arg: message key (orderId ensures all events for one order
 *                 go to the same partition — important for ordering)
 *   - Third arg: the event object (serialized to JSON automatically)
 *
 * Step 2b (optional but recommended): attach a callback to log success/failure:
 *
 *     kafkaTemplate.send(...).whenComplete((result, ex) -> {
 *         if (ex != null) {
 *             log.error("Failed to publish OrderPlacedEvent for order {}: {}",
 *                 event.getOrderId(), ex.getMessage());
 *         } else {
 *             log.info("Published OrderPlacedEvent for order {} to partition {}",
 *                 event.getOrderId(), result.getRecordMetadata().partition());
 *         }
 *     });
 *
 * When done: check Kafka UI (http://localhost:9093) — topic "order.placed"
 * should show messages after placing an order.
 */
@Component
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    public OrderEventProducer(KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publish an OrderPlacedEvent so downstream services (payment, notification) can react.
     *
     * @param event fully populated event — fields are set by OrderService before calling this
     */
    public void publishOrderPlaced(OrderPlacedEvent event) {
        // ── TODO Task 2a ──────────────────────────────────────────────────────
        // kafkaTemplate.send(KafkaTopics.ORDER_PLACED, event.getOrderId(), event);

        // ── TODO Task 2b (optional) ───────────────────────────────────────────
        // .whenComplete((result, ex) -> { ... })

        throw new UnsupportedOperationException(
            "TODO Task 2: implement Kafka producer. " +
            "See Javadoc above for step-by-step instructions.");
    }
}
