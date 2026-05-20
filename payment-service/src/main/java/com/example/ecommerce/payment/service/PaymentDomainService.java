package com.example.ecommerce.payment.service;

import com.example.ecommerce.payment.entity.Payment;
import com.example.ecommerce.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Mock payment processing — PRE-BUILT, do not modify.
 *
 * Always approves payments (simulates 100% success rate).
 * Called from OrderEventConsumer (Task 3).
 */
@Service
public class PaymentDomainService {

    private static final Logger log = LoggerFactory.getLogger(PaymentDomainService.class);

    private final PaymentRepository paymentRepository;

    public PaymentDomainService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /**
     * Process payment for an order. Mock implementation — always succeeds.
     *
     * @param orderId  the order being paid for
     * @param amount   the amount to charge (informational only in mock)
     * @return the persisted Payment entity
     */
    public Payment processPayment(String orderId, BigDecimal amount) {
        log.info("Processing payment for order {}, amount={}", orderId, amount);

        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setOrderId(orderId);
        payment.setAmount(amount != null ? amount : BigDecimal.ZERO);
        payment.setSuccess(true);  // mock: always succeeds
        payment.setProcessedAt(Instant.now());

        Payment saved = paymentRepository.save(payment);
        log.info("Payment {} processed successfully for order {}", saved.getId(), orderId);
        return saved;
    }
}
