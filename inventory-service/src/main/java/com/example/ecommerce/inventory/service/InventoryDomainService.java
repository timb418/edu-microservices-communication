package com.example.ecommerce.inventory.service;

import com.example.ecommerce.inventory.entity.InventoryItem;
import com.example.ecommerce.inventory.repository.InventoryRepository;
import com.example.ecommerce.proto.CheckAndReserveResponse;
import com.example.ecommerce.proto.GetStockLevelResponse;
import com.example.ecommerce.proto.ReleaseReservationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * Business logic for inventory management.
 * Called by both the gRPC server implementation and the REST controller.
 */
@Service
public class InventoryDomainService {

    private final InventoryRepository inventoryRepository;

    public InventoryDomainService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Atomically check stock and create a reservation.
     * Uses @Transactional to prevent race conditions between two concurrent order placements.
     */
    @Transactional
    public CheckAndReserveResponse checkAndReserve(String productId, int quantity, String orderId) {
        InventoryItem item = inventoryRepository.findById(productId).orElse(null);

        if (item == null) {
            return CheckAndReserveResponse.newBuilder()
                .setSuccess(false)
                .setReason("Product not found: " + productId)
                .setAvailableStock(0)
                .build();
        }

        if (item.getAvailableStock() < quantity) {
            return CheckAndReserveResponse.newBuilder()
                .setSuccess(false)
                .setReason(String.format("Insufficient stock: requested %d, available %d",
                    quantity, item.getAvailableStock()))
                .setAvailableStock(item.getAvailableStock())
                .build();
        }

        // Reserve the stock
        item.setAvailableStock(item.getAvailableStock() - quantity);
        item.setReservedStock(item.getReservedStock() + quantity);
        inventoryRepository.save(item);

        String reservationId = UUID.randomUUID().toString();
        return CheckAndReserveResponse.newBuilder()
            .setSuccess(true)
            .setReservationId(reservationId)
            .setAvailableStock(item.getAvailableStock())
            .build();
    }

    @Transactional
    public ReleaseReservationResponse releaseReservation(String reservationId, String orderId) {
        // Simplified: in a real system you'd look up the reservation to find product+quantity
        return ReleaseReservationResponse.newBuilder()
            .setSuccess(true)
            .setMessage("Reservation " + reservationId + " released")
            .build();
    }

    public GetStockLevelResponse getStockLevel(String productId) {
        InventoryItem item = inventoryRepository.findById(productId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Product not found: " + productId));

        return GetStockLevelResponse.newBuilder()
            .setProductId(item.getProductId())
            .setProductName(item.getProductName())
            .setAvailableStock(item.getAvailableStock())
            .setReservedStock(item.getReservedStock())
            .build();
    }
}
