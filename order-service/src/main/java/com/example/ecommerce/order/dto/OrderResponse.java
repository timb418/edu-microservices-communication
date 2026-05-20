package com.example.ecommerce.order.dto;

import com.example.ecommerce.order.entity.Order;
import com.example.ecommerce.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class OrderResponse {
    private String id;
    private String productId;
    private int quantity;
    private BigDecimal amount;
    private String userId;
    private OrderStatus status;
    private String reservationId;
    private Instant createdAt;
    private Instant updatedAt;

    public static OrderResponse from(Order order) {
        OrderResponse r = new OrderResponse();
        r.id = order.getId();
        r.productId = order.getProductId();
        r.quantity = order.getQuantity();
        r.amount = order.getAmount();
        r.userId = order.getUserId();
        r.status = order.getStatus();
        r.reservationId = order.getReservationId();
        r.createdAt = order.getCreatedAt();
        r.updatedAt = order.getUpdatedAt();
        return r;
    }

    public String getId() { return id; }
    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getAmount() { return amount; }
    public String getUserId() { return userId; }
    public OrderStatus getStatus() { return status; }
    public String getReservationId() { return reservationId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
