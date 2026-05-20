package com.example.ecommerce.order.service;

import com.example.ecommerce.proto.CheckAndReserveRequest;
import com.example.ecommerce.proto.CheckAndReserveResponse;
import com.example.ecommerce.proto.InventoryServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * gRPC client for calling the Inventory Service.
 *
 * The gRPC channel is automatically configured by grpc-client-spring-boot-starter
 * using the address in application.yml:
 *
 *   grpc.client.inventory-service.address = static://localhost:9090
 *
 * The @GrpcClient annotation below injects a ready-to-use blocking stub —
 * no manual channel management needed.
 *
 * ─────────────────────────────────────────────
 * TASK 1 — Implement the gRPC call
 * ─────────────────────────────────────────────
 * Step 1a: Build a CheckAndReserveRequest using the proto-generated builder:
 *
 *     CheckAndReserveRequest request = CheckAndReserveRequest.newBuilder()
 *         .setProductId(productId)
 *         .setQuantity(quantity)
 *         .setOrderId(orderId)
 *         .build();
 *
 * Step 1b: Call the stub and return the response:
 *
 *     return inventoryStub.checkAndReserve(request);
 *
 * When done: POST /api/orders should no longer throw UnsupportedOperationException.
 * You should see a log line in the inventory-service terminal:
 *   "gRPC checkAndReserve: productId=PROD-001, quantity=2"
 */
@Component
public class InventoryGrpcClient {

    private static final Logger log = LoggerFactory.getLogger(InventoryGrpcClient.class);

    // Injected by grpc-client-spring-boot-starter — channel target from application.yml
    @GrpcClient("inventory-service")
    private InventoryServiceGrpc.InventoryServiceBlockingStub inventoryStub;

    /**
     * Check stock availability and atomically reserve the requested quantity.
     *
     * @param productId the product to check (e.g. "PROD-001")
     * @param quantity  number of units to reserve (must be > 0)
     * @param orderId   used by inventory-service for idempotency
     * @return proto response — check .getSuccess() before continuing
     */
    public CheckAndReserveResponse checkAndReserve(String productId, int quantity, String orderId) {
        // ── TODO Task 1a ──────────────────────────────────────────────────────
        // Build the request using the proto builder pattern.
        //
        // CheckAndReserveRequest request = CheckAndReserveRequest.newBuilder()
        //     ...
        //     .build();

        // ── TODO Task 1b ──────────────────────────────────────────────────────
        // Make the blocking gRPC call and return the response.
        //
        // return inventoryStub.checkAndReserve(request);

        throw new UnsupportedOperationException(
            "TODO Task 1: implement gRPC call to inventory-service. " +
            "See Javadoc above for step-by-step instructions.");
    }

    /**
     * Fallback — called automatically when checkAndReserve() fails or times out.
     *
     * Returns a synthetic "unavailable" response so the caller receives a clean
     * rejection instead of propagating the exception up the stack.
     *
     * Note: the method signature must match checkAndReserve() exactly, with an
     * extra Throwable parameter at the end.
     */
    public CheckAndReserveResponse checkAndReserveFallback(String productId, int quantity,
                                                            String orderId, Throwable cause) {
        log.warn("Inventory service call failed, using fallback: {}", cause.getMessage());
        return CheckAndReserveResponse.newBuilder()
            .setSuccess(false)
            .setReason("Inventory service unavailable: " + cause.getMessage())
            .setAvailableStock(0)
            .build();
    }
}
