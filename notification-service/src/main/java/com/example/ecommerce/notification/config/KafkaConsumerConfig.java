package com.example.ecommerce.notification.config;

import com.example.ecommerce.notification.messaging.OrderPlacedEvent;
import com.example.ecommerce.notification.messaging.PaymentCompletedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * PRE-BUILT — configures two separate Kafka consumer factories.
 *
 * Why two factories? Because notification-service consumes TWO different event types
 * (OrderPlacedEvent and PaymentCompletedEvent), each needing its own deserializer config.
 *
 * The default Spring Kafka auto-configuration only supports one type per consumer group.
 * Here we explicitly wire two ContainerFactory beans:
 *   - orderPlacedContainerFactory   → used by @KafkaListener(containerFactory = "orderPlacedContainerFactory")
 *   - paymentCompletedContainerFactory → used by @KafkaListener(containerFactory = "paymentCompletedContainerFactory")
 *
 * TASK 4 UPDATE: When implementing Task 4, specify the containerFactory in each @KafkaListener:
 *
 *   @KafkaListener(topics = KafkaTopics.ORDER_PLACED,
 *                  groupId = "notification-service",
 *                  containerFactory = "orderPlacedContainerFactory")
 *   public void onOrderPlaced(OrderPlacedEvent event) { ... }
 *
 *   @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED,
 *                  groupId = "notification-service",
 *                  containerFactory = "paymentCompletedContainerFactory")
 *   public void onPaymentCompleted(PaymentCompletedEvent event) { ... }
 */
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> orderPlacedContainerFactory() {
        ConsumerFactory<String, OrderPlacedEvent> factory = new DefaultKafkaConsumerFactory<>(
            commonProps("notification-service-order"),
            new StringDeserializer(),
            new JsonDeserializer<>(OrderPlacedEvent.class, false)
        );
        ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> containerFactory =
            new ConcurrentKafkaListenerContainerFactory<>();
        containerFactory.setConsumerFactory(factory);
        return containerFactory;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentCompletedEvent> paymentCompletedContainerFactory() {
        ConsumerFactory<String, PaymentCompletedEvent> factory = new DefaultKafkaConsumerFactory<>(
            commonProps("notification-service-payment"),
            new StringDeserializer(),
            new JsonDeserializer<>(PaymentCompletedEvent.class, false)
        );
        ConcurrentKafkaListenerContainerFactory<String, PaymentCompletedEvent> containerFactory =
            new ConcurrentKafkaListenerContainerFactory<>();
        containerFactory.setConsumerFactory(factory);
        return containerFactory;
    }

    private Map<String, Object> commonProps(String groupId) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return props;
    }
}
