package com.example.ecommerce.notification.service;

import com.example.ecommerce.notification.messaging.OrderPlacedEvent;
import com.example.ecommerce.notification.messaging.PaymentCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Mock notification sender — PRE-BUILT, do not modify.
 *
 * Logs notifications to the console (simulates email/push/SMS).
 * Called from NotificationEventConsumer (Task 4) after implementing @KafkaListener methods.
 *
 * When Task 4 is done, you will see lines like:
 *   [ORDER NOTIFICATION] Order confirmation for order abc123: 2x PROD-001 = $59.98
 *   [PAYMENT NOTIFICATION] Payment confirmed for order abc123 (paymentId: xyz789)
 * in the notification-service terminal.
 */
@Service
public class NotificationLogger {

    private static final Logger log = LoggerFactory.getLogger(NotificationLogger.class);

    public void logOrderConfirmation(OrderPlacedEvent event) {
        log.info("══════════════════════════════════════════════════════════");
        log.info("[ORDER NOTIFICATION] Order confirmation for order {}: {}x {} = ${}",
            event.getOrderId(),
            event.getQuantity(),
            event.getProductId(),
            event.getAmount());
        log.info("  → User {} would receive: 'Your order has been placed!'", event.getUserId());
        log.info("══════════════════════════════════════════════════════════");
    }

    public void logPaymentConfirmation(PaymentCompletedEvent event) {
        log.info("══════════════════════════════════════════════════════════");
        if (event.isSuccess()) {
            log.info("[PAYMENT NOTIFICATION] Payment CONFIRMED for order {} (paymentId: {})",
                event.getOrderId(), event.getPaymentId());
            log.info("  → User would receive: 'Your payment was successful!'");
        } else {
            log.info("[PAYMENT NOTIFICATION] Payment FAILED for order {}: {}",
                event.getOrderId(), event.getFailureReason());
            log.info("  → User would receive: 'Payment failed — please retry.'");
        }
        log.info("══════════════════════════════════════════════════════════");
    }
}
