package com.example.ecommerce.order.dto;

public class CreateOrderRequest {
    private String productId;
    private int quantity;
    private String userId;

    public CreateOrderRequest() {}

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
