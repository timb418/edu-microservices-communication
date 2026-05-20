package com.example.ecommerce.order.messaging;

/**
 * Kafka topic name constants shared across producers and consumers in this service.
 * The same topic names exist in payment-service and notification-service.
 */
public final class KafkaTopics {
    private KafkaTopics() {}

    /** Published by order-service when a new order is placed (Task 2). */
    public static final String ORDER_PLACED = "order.placed";

    /** Published by payment-service after processing payment (Task 3).
     *  Consumed by order-service (Task 5) and notification-service (Task 4). */
    public static final String PAYMENT_COMPLETED = "payment.completed";
}
