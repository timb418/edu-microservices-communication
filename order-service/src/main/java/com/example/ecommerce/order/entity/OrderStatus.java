package com.example.ecommerce.order.entity;

public enum OrderStatus {
    /** Order created, inventory reserved, waiting for payment confirmation. */
    PENDING,

    /** Payment service confirmed successful payment. */
    PAYMENT_CONFIRMED,

    /** Payment service reported payment failure. */
    PAYMENT_FAILED,

    /** Order has been cancelled. */
    CANCELLED
}
