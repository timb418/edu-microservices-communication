package com.example.ecommerce.inventory.controller;

import com.example.ecommerce.inventory.entity.InventoryItem;
import com.example.ecommerce.inventory.repository.InventoryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoint for viewing inventory state.
 * Useful for verifying that gRPC reservations (Task 1) actually reduced availableStock.
 *
 * GET /api/inventory               — list all products
 * GET /api/inventory/{productId}   — view single product stock
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping
    public List<InventoryItem> listAll() {
        return inventoryRepository.findAll();
    }

    @GetMapping("/{productId}")
    public Map<String, Object> getProduct(@PathVariable String productId) {
        InventoryItem item = inventoryRepository.findById(productId)
            .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND, "product not found"));

        return Map.of(
            "productId", item.getProductId(),
            "productName", item.getProductName(),
            "availableStock", item.getAvailableStock(),
            "reservedStock", item.getReservedStock()
        );
    }
}
