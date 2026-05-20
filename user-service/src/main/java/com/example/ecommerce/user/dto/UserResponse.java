package com.example.ecommerce.user.dto;

import com.example.ecommerce.user.entity.User;

import java.time.Instant;

public class UserResponse {
    private String id;
    private String name;
    private String email;
    private Instant createdAt;

    public static UserResponse from(User user) {
        UserResponse r = new UserResponse();
        r.id = user.getId();
        r.name = user.getName();
        r.email = user.getEmail();
        r.createdAt = user.getCreatedAt();
        return r;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Instant getCreatedAt() { return createdAt; }
}
