package com.example.ecommerce.payment.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes payment.completed events to Kafka.
 * Called from OrderEventConsumer (Task 3) after payment is processed.
 *
 * PRE-BUILT — you do not need to implement this class.
 * It is called by your Task 3 implementation in OrderEventConsumer.
 */
@Component
public class PaymentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventProducer.class);

    private final KafkaTemplate<String, PaymentCompletedEvent> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, PaymentCompletedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Publishing payment.completed for order {}: success={}",
            event.getOrderId(), event.isSuccess());

        kafkaTemplate.send(KafkaTopics.PAYMENT_COMPLETED, event.getOrderId(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish payment.completed for order {}: {}",
                        event.getOrderId(), ex.getMessage());
                } else {
                    log.info("payment.completed published for order {} to partition {}",
                        event.getOrderId(), result.getRecordMetadata().partition());
                }
            });
    }
}
