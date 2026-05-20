package com.example.ecommerce.payment.controller;

import com.example.ecommerce.payment.entity.Payment;
import com.example.ecommerce.payment.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * REST endpoint to view payment records — useful for verifying Task 3.
 *
 * GET /api/payments                    — list all payments
 * GET /api/payments/by-order/{orderId} — find payment for a specific order
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;

    public PaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public List<Payment> listAll() {
        return paymentRepository.findAll();
    }

    @GetMapping("/by-order/{orderId}")
    public Payment getByOrder(@PathVariable String orderId) {
        return paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No payment found for order: " + orderId));
    }
}
