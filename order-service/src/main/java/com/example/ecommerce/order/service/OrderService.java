package com.example.ecommerce.order.service;

import com.example.ecommerce.order.dto.CreateOrderRequest;
import com.example.ecommerce.order.dto.OrderResponse;
import com.example.ecommerce.order.entity.Order;
import com.example.ecommerce.order.entity.OrderStatus;
import com.example.ecommerce.order.exception.InsufficientStockException;
import com.example.ecommerce.order.messaging.OrderEventProducer;
import com.example.ecommerce.order.messaging.OrderPlacedEvent;
import com.example.ecommerce.order.repository.OrderRepository;
import com.example.ecommerce.proto.CheckAndReserveResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Order creation orchestration — PRE-BUILT shell.
 *
 * This class ties together the gRPC client (Task 1) and Kafka producer (Task 2).
 * The orchestration flow is already written; it will fail at steps 2 and 4
 * until those tasks are implemented.
 *
 * Flow for createOrder():
 *   1. Validate request                          [pre-built]
 *   2. Call inventoryGrpcClient.checkAndReserve  [throws until Task 1 done]
 *   3. Persist Order with status=PENDING          [pre-built]
 *   4. Publish OrderPlacedEvent via Kafka         [throws until Task 2 done]
 *   5. Return OrderResponse                       [pre-built]
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    // Mock price per unit — in a real system this would come from a product service
    private static final BigDecimal PRICE_PER_UNIT = new BigDecimal("29.99");

    private final OrderRepository orderRepository;
    private final InventoryGrpcClient inventoryGrpcClient;
    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository orderRepository,
                        InventoryGrpcClient inventoryGrpcClient,
                        OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.inventoryGrpcClient = inventoryGrpcClient;
        this.orderEventProducer = orderEventProducer;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        // Step 1: Validate
        if (request.getProductId() == null || request.getProductId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productId is required");
        }
        if (request.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be > 0");
        }

        String orderId = UUID.randomUUID().toString();
        log.info("Creating order {} for product={} qty={}", orderId, request.getProductId(), request.getQuantity());

        // Step 2: gRPC call to inventory-service (Task 1 — throws until implemented)
        CheckAndReserveResponse inventoryResponse = inventoryGrpcClient.checkAndReserve(
            request.getProductId(),
            request.getQuantity(),
            orderId
        );

        if (!inventoryResponse.getSuccess()) {
            log.warn("Order {} rejected — inventory: {}", orderId, inventoryResponse.getReason());
            throw new InsufficientStockException(inventoryResponse.getReason());
        }

        log.info("Inventory reserved for order {}: reservationId={}",
            orderId, inventoryResponse.getReservationId());

        // Step 3: Persist order
        Order order = new Order();
        order.setId(orderId);
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setAmount(PRICE_PER_UNIT.multiply(BigDecimal.valueOf(request.getQuantity())));
        order.setUserId(request.getUserId());
        order.setStatus(OrderStatus.PENDING);
        order.setReservationId(inventoryResponse.getReservationId());
        order.setCreatedAt(Instant.now());
        orderRepository.save(order);

        // Step 4: Publish event to Kafka (Task 2 — throws until implemented)
        OrderPlacedEvent event = new OrderPlacedEvent(
            order.getId(),
            order.getProductId(),
            order.getQuantity(),
            order.getAmount(),
            order.getUserId(),
            order.getCreatedAt()
        );
        orderEventProducer.publishOrderPlaced(event);

        log.info("Order {} created successfully, event published to Kafka", orderId);

        // Step 5: Return response
        return OrderResponse.from(order);
    }

    public OrderResponse getOrder(String id) {
        return orderRepository.findById(id)
            .map(OrderResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "order not found"));
    }

    public List<OrderResponse> listOrders() {
        return orderRepository.findAll().stream()
            .map(OrderResponse::from)
            .collect(Collectors.toList());
    }
}
