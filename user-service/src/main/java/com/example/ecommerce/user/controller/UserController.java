package com.example.ecommerce.user.controller;

import com.example.ecommerce.user.dto.CreateUserRequest;
import com.example.ecommerce.user.dto.UserResponse;
import com.example.ecommerce.user.service.UserDomainService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REFERENCE IMPLEMENTATION — fully pre-built.
 *
 * This service demonstrates the standard pattern for all REST services:
 *   - Controller delegates to a domain service
 *   - DTOs decouple the API layer from JPA entities
 *   - Spring handles JSON serialization automatically
 *
 * Use this as a model when reading other services.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserDomainService userDomainService;

    public UserController(UserDomainService userDomainService) {
        this.userDomainService = userDomainService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody CreateUserRequest request) {
        return userDomainService.createUser(request);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable String id) {
        return userDomainService.getUser(id);
    }

    @GetMapping
    public List<UserResponse> listUsers() {
        return userDomainService.listUsers();
    }
}
