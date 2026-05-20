package com.example.ecommerce.notification.messaging;

import com.example.ecommerce.notification.service.NotificationLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Consumes events from both Kafka topics and triggers mock notifications.
 *
 * ─────────────────────────────────────────────
 * TASK 4 — Implement multi-topic Kafka consumer
 * ─────────────────────────────────────────────
 * File: notification-service/.../messaging/NotificationEventConsumer.java
 *
 * You need to implement TWO separate listener methods, each with its own @KafkaListener:
 *
 * ── Step 4a: order.placed listener ───────────────────────────────────────────
 *
 *     @KafkaListener(topics = KafkaTopics.ORDER_PLACED, groupId = "notification-service")
 *     public void onOrderPlaced(OrderPlacedEvent event) {
 *         log.info("Received order.placed for order {}", event.getOrderId());
 *         notificationLogger.logOrderConfirmation(event);
 *     }
 *
 * ── Step 4b: payment.completed listener ──────────────────────────────────────
 *
 *     @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "notification-service")
 *     public void onPaymentCompleted(PaymentCompletedEvent event) {
 *         log.info("Received payment.completed for order {}", event.getOrderId());
 *         notificationLogger.logPaymentConfirmation(event);
 *     }
 *
 * Important notes:
 *   - Each method needs its OWN @KafkaListener annotation (cannot share one annotation
 *     between different event types — the deserializer handles one type per consumer config)
 *   - Use groupId = "notification-service" for both — they share the same consumer group
 *     but listen to different topics
 *   - notificationLogger methods are pre-built and handle the actual logging
 *
 * Deserialization is configured in application.yml separately for each topic
 * via a custom ConcurrentKafkaListenerContainerFactory (see KafkaConsumerConfig.java).
 *
 * When done: check this service's terminal for ══ notification log lines ══
 * after placing an order through the gateway.
 */
@Component
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationLogger notificationLogger;

    public NotificationEventConsumer(NotificationLogger notificationLogger) {
        this.notificationLogger = notificationLogger;
    }

    // ── TODO Task 4a ──────────────────────────────────────────────────────────
    // Add @KafkaListener for ORDER_PLACED and implement onOrderPlaced(OrderPlacedEvent event)


    // ── TODO Task 4b ──────────────────────────────────────────────────────────
    // Add @KafkaListener for PAYMENT_COMPLETED and implement onPaymentCompleted(PaymentCompletedEvent event)
}
