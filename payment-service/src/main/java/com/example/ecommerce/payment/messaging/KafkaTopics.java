package com.example.ecommerce.payment.messaging;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String ORDER_PLACED      = "order.placed";
    public static final String PAYMENT_COMPLETED = "payment.completed";
}
