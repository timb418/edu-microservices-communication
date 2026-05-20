# Microservices Communication Patterns — Training Project

A hands-on scaffold for practicing inter-service communication in a Java/Spring Boot stack.
The project compiles and starts, but all communication paths are broken until you implement the TODOs.

---

## What You'll Practice

| Pattern | Technologies | Task |
|---|---|---|
| Synchronous RPC | gRPC + Protocol Buffers | Task 1 |
| Async event publishing | Apache Kafka producer | Task 2 |
| Async event consuming | Kafka consumer + chain | Task 3 |
| Multi-topic consumer | Kafka `@KafkaListener` | Task 4 |
| Event feedback loop | Kafka consumer chain | Task 5 |
| Infrastructure LB | Nginx upstream config | Task 6 |
| Fault tolerance | Resilience4j circuit breaker | Task 7 |

---

## Architecture

```
                        ┌─────────────────────┐
  curl / Postman ──────►│   API Gateway :8080  │  Spring Cloud Gateway
                        │  (Spring Cloud LB)   │
                        └──────────┬──────────┘
                                   │  REST
              ┌────────────────────┼─────────────────────┐
              │                    │                     │
              ▼                    ▼                     ▼
    ┌──────────────┐    ┌───────────────────┐   ┌──────────────┐
    │ user-service │    │  Nginx LB :8090   │   │  inventory-  │
    │    :8086     │    │   (Task 6)        │   │  service     │
    │  [pre-built] │    └────────┬──────────┘   │  REST :8083  │
    └──────────────┘             │ HTTP         │  gRPC :9090  │
                          ┌──────┴──────┐       │  [pre-built] │
                          │             │       └──────▲───────┘
                   order- │      order- │              │ gRPC (Task 1)
                   service│      service│              │
                    :8081 │       :8082 │◄─────────────┘
                          └──────┬──────┘
                                 │
                    Kafka topic: order.placed  (Task 2)
                                 │
                    ┌────────────┼────────────┐
                    ▼                         ▼
          ┌──────────────────┐    ┌─────────────────────┐
          │  payment-service │    │ notification-service │
          │      :8084       │    │        :8085         │
          │  (TODO Task 3)   │    │   (TODO Task 4)      │
          └────────┬─────────┘    └─────────────────────┘
                   │
          Kafka topic: payment.completed  (Task 3)
                   │
          ┌────────┴──────────────────────────┐
          ▼                                   ▼
   order-service                   notification-service
   (TODO Task 5)                    (TODO Task 4b)
   updates Order status
```

---

## Prerequisites

- Java 17+ (`java -version`)
- Maven 3.9+ (`mvn -version`)
- Docker Desktop (`docker info`)

Required ports (must be free before starting):

| Port | Service |
|------|---------|
| 2181 | Zookeeper |
| 9092 | Kafka |
| 9093 | Kafka UI |
| 8080 | API Gateway |
| 8081 | Order Service instance 1 |
| 8082 | Order Service instance 2 |
| 8083 | Inventory Service (REST) |
| 8084 | Payment Service |
| 8085 | Notification Service |
| 8086 | User Service |
| 8090 | Nginx |
| 9090 | Inventory Service (gRPC) |

---

## Quick Start

### Step 1 — Start infrastructure
```bash
docker compose up -d
# Wait ~15 seconds for Kafka to become ready
# Kafka UI: http://localhost:9093
```

### Step 2 — Build the project
```bash
# Build shared-proto first (generates gRPC stubs from inventory.proto)
mvn install -pl shared-proto

# Build everything (should succeed even with TODOs — they throw at runtime, not compile time)
mvn package -DskipTests
```

### Step 3 — Start each service in a separate terminal

Open 7 terminal windows and run one command per window:

```bash
# Terminal 1 — User Service (reference implementation, works immediately)
cd user-service && mvn spring-boot:run

# Terminal 2 — Inventory Service (gRPC server, works immediately)
cd inventory-service && mvn spring-boot:run

# Terminal 3 — Order Service instance 1
cd order-service && SERVER_PORT=8081 mvn spring-boot:run

# Terminal 4 — Order Service instance 2 (for load balancing demo)
cd order-service && SERVER_PORT=8082 mvn spring-boot:run

# Terminal 5 — Payment Service
cd payment-service && mvn spring-boot:run

# Terminal 6 — Notification Service
cd notification-service && mvn spring-boot:run

# Terminal 7 — API Gateway (start last)
cd api-gateway && mvn spring-boot:run
```

### Step 4 — Run verify.sh to see what's broken
```bash
./verify.sh
```

You'll see Tasks 1–3 failing. That's expected — start implementing!

---

## Why The Project Doesn't Work Yet

All communication paths between services throw `UnsupportedOperationException` until you implement the TODO methods. The services start up fine, REST endpoints respond, SQLite databases are created — only the inter-service communication is missing.

**user-service** works completely out of the box. Use it as a reference.

Try this immediately after starting all services:
```bash
# This works (user-service is pre-built):
curl -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","email":"alice@example.com"}'

# This fails with UnsupportedOperationException (Task 1 not done):
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":2,"userId":"user-1"}'
```

---

## The Tasks

Implement in this order: **1 → 2 → 3 → 5 → 4 → 7 → 6**

---

### Task 1 — gRPC Client
**File**: `order-service/src/main/java/com/example/ecommerce/order/service/InventoryGrpcClient.java`

**What**: Implement `checkAndReserve()` — build the proto request object and call the blocking stub.

**How**:
```java
CheckAndReserveRequest request = CheckAndReserveRequest.newBuilder()
    .setProductId(productId)
    .setQuantity(quantity)
    .setOrderId(orderId)
    .build();
return inventoryStub.checkAndReserve(request);
```

**Verify**:
```bash
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":2,"userId":"u1"}'
# Expected: {"id":"...","status":"PENDING",...}  (but still fails at Task 2)

# Check inventory was decremented:
curl http://localhost:8083/api/inventory/PROD-001
# availableStock should decrease by 2
```

**Learn**: Protocol Buffers builder pattern, gRPC blocking stubs, `@GrpcClient` injection.

---

### Task 2 — Kafka Producer
**File**: `order-service/src/main/java/com/example/ecommerce/order/messaging/OrderEventProducer.java`

**What**: Publish an `OrderPlacedEvent` to the `order.placed` Kafka topic.

**How**:
```java
kafkaTemplate.send(KafkaTopics.ORDER_PLACED, event.getOrderId(), event)
    .whenComplete((result, ex) -> {
        if (ex != null) log.error("Publish failed: {}", ex.getMessage());
        else log.info("Published to partition {}", result.getRecordMetadata().partition());
    });
```

**Verify**:
- Open Kafka UI: http://localhost:9093 → Topics → `order.placed` → Messages
- Place an order — a message should appear within 1 second.
- `curl -X POST http://localhost:8080/api/orders ...` — now returns `{"status":"PENDING"}` successfully

**Learn**: `KafkaTemplate.send()`, message keys (why orderId is used as key), partition assignment.

---

### Task 3 — Kafka Consumer + Producer (Payment Service)
**File**: `payment-service/src/main/java/com/example/ecommerce/payment/messaging/OrderEventConsumer.java`

**What**: Add `@KafkaListener` to consume `order.placed`, process payment, publish `payment.completed`.

**How**:
```java
@KafkaListener(topics = KafkaTopics.ORDER_PLACED, groupId = "payment-service")
public void onOrderPlaced(OrderPlacedEvent event) {
    Payment payment = paymentDomainService.processPayment(event.getOrderId(), event.getAmount());
    PaymentCompletedEvent completedEvent = new PaymentCompletedEvent(
        event.getOrderId(), payment.getId(), payment.isSuccess(),
        payment.getFailureReason(), Instant.now());
    paymentEventProducer.publishPaymentCompleted(completedEvent);
}
```

**Verify**:
- Kafka UI → `payment.completed` topic — messages should appear after placing an order
- `curl http://localhost:8084/api/payments/by-order/{orderId}` — payment record exists

**Learn**: `@KafkaListener`, consumer groups, chaining producers inside consumers.

---

### Task 4 — Multi-Topic Consumer (Notification Service)
**File**: `notification-service/src/main/java/com/example/ecommerce/notification/messaging/NotificationEventConsumer.java`

**What**: Add two `@KafkaListener` methods — one for each topic — that trigger log notifications.

**Important**: Each method needs its own `containerFactory` parameter (see `KafkaConsumerConfig.java`).

**How**:
```java
@KafkaListener(topics = KafkaTopics.ORDER_PLACED,
               groupId = "notification-service",
               containerFactory = "orderPlacedContainerFactory")
public void onOrderPlaced(OrderPlacedEvent event) {
    log.info("Received order.placed for order {}", event.getOrderId());
    notificationLogger.logOrderConfirmation(event);
}

@KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED,
               groupId = "notification-service",
               containerFactory = "paymentCompletedContainerFactory")
public void onPaymentCompleted(PaymentCompletedEvent event) {
    log.info("Received payment.completed for order {}", event.getOrderId());
    notificationLogger.logPaymentConfirmation(event);
}
```

**Verify**: Check notification-service terminal for `══` bordered notification lines.

**Learn**: Multiple `@KafkaListener` per class, custom `ConcurrentKafkaListenerContainerFactory` for different event types.

---

### Task 5 — Feedback Consumer (Order Service)
**File**: `order-service/src/main/java/com/example/ecommerce/order/service/PaymentEventConsumer.java`

**What**: Consume `payment.completed` and update the Order's status to `PAYMENT_CONFIRMED` or `PAYMENT_FAILED`.

**How**:
```java
@KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED,
               groupId = "order-service-payment-consumer")
public void onPaymentCompleted(PaymentCompletedEvent event) {
    orderRepository.findById(event.getOrderId()).ifPresentOrElse(
        order -> {
            order.setStatus(event.isSuccess()
                ? OrderStatus.PAYMENT_CONFIRMED
                : OrderStatus.PAYMENT_FAILED);
            order.setUpdatedAt(Instant.now());
            orderRepository.save(order);
            log.info("Order {} status → {}", event.getOrderId(), order.getStatus());
        },
        () -> log.warn("payment.completed for unknown order: {}", event.getOrderId())
    );
}
```

**Verify**:
```bash
# Place order, wait ~3 seconds, then check status:
ORDER_ID=$(curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":1}' | python3 -c "import sys,json;print(json.load(sys.stdin)['id'])")

sleep 4

curl http://localhost:8080/api/orders/$ORDER_ID
# Expected: "status":"PAYMENT_CONFIRMED"
```

**Learn**: Consumer groups (different groupId = independent copy of messages), event-driven state updates.

---

### Task 6 — Nginx Load Balancing
**File**: `nginx/nginx.conf`

**What**: Fill in the `upstream order_service_cluster` block with the two order-service addresses.

**How**:
```nginx
upstream order_service_cluster {
    server host.docker.internal:8081;
    server host.docker.internal:8082;
}
```

After editing, reload Nginx:
```bash
docker compose restart nginx
```

**Verify**:
```bash
# Send 6 requests and watch both order-service terminals:
for i in $(seq 1 6); do
  curl -s http://localhost:8090/api/orders > /dev/null
  echo "Request $i sent"
done
# Both terminals (8081 and 8082) should show incoming requests
```

Optional extensions:
- Replace default round-robin with `least_conn;` — compare behavior under load
- Add `max_fails=3 fail_timeout=30s` to each server for passive health checking
- Stop one instance — observe Nginx automatically route to the other

**Learn**: Nginx upstream config, load balancing algorithms, `host.docker.internal` for host-to-container networking.

---

### Task 7 — Circuit Breaker

**What**: Add a Resilience4j circuit breaker to protect the call to `inventory-service`.
When inventory-service is down, orders should fail fast with a clean error — not hang until timeout.

**Hints**:
- Resilience4j is already on the classpath (`resilience4j-spring-boot3` + `spring-boot-starter-aop`)
- The circuit breaker config is already in `application.yml` under `resilience4j.circuitbreaker.instances.inventoryService`
- A fallback method `checkAndReserveFallback` already exists in `InventoryGrpcClient` — its signature shows how Resilience4j expects fallbacks to be declared
- Figure out: which method makes the external call? What annotation goes on it? What parameters does the annotation need?

**Test**:
1. Start all services normally — orders should work
2. Stop inventory-service (Ctrl+C in its terminal)
3. Place 10+ orders — watch the circuit breaker open (requests fail fast with fallback message instead of timeout)
4. Restart inventory-service — circuit transitions to half-open, then closed

**Verify**:
```bash
# With inventory-service stopped:
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":1}'
# Expected: {"message":"Inventory service unavailable (circuit open): ..."}
# NOT a timeout or 500 error

# Check circuit state:
curl http://localhost:8081/actuator/health | python3 -m json.tool | grep -A5 inventoryService
```

**Learn**: Circuit breaker pattern, Resilience4j `@CircuitBreaker`, fallback methods, AOP-based annotations.

---

## Running the Full Verification

After completing all tasks:
```bash
./verify.sh
```

Expected output:
```
═══ Infrastructure ═══
[PASS] Kafka UI reachable
[PASS] Nginx reachable

═══ User Service (REST baseline — pre-built) ═══
[PASS] Create user via gateway → user created

═══ Inventory Service (REST stock view — pre-built) ═══
[PASS] PROD-001 stock visible: availableStock=94

═══ Task 1 + 2 — Order creation (gRPC + Kafka producer) ═══
[PASS] Order created with status=PENDING (Tasks 1+2 working)

═══ Task 3 + 5 — Kafka consumer chain (payment flow) ═══
[PASS] Order status updated to PAYMENT_CONFIRMED (Tasks 3+5 working)
[PASS] Payment record created in payment-service (Task 3 working)

═══ Task 4 — Notification Service (manual check) ═══
[SKIP] Notification Service — verify manually in terminal

═══ Task 6 — Nginx Load Balancing ═══
[PASS] All 6 Nginx requests returned 200 (Task 6 infrastructure working)

═══ Task 7 — Circuit Breaker ═══
[PASS] Circuit breaker fallback active (Task 7 working)

════════════════════════════════════════════════════
 Results: 9 passed  0 failed  1 skipped
════════════════════════════════════════════════════
```

---

## Useful Endpoints

| Service | URL | Purpose |
|---|---|---|
| API Gateway | `http://localhost:8080/api/orders` | Entry point for orders |
| API Gateway | `http://localhost:8080/api/users` | Entry point for users |
| Nginx | `http://localhost:8090/api/orders` | Direct LB endpoint (Task 6) |
| Inventory REST | `http://localhost:8083/api/inventory` | Verify stock levels |
| Payment REST | `http://localhost:8084/api/payments` | Verify payment records |
| Kafka UI | `http://localhost:9093` | Browse topics + messages |
| Circuit Breaker health | `http://localhost:8081/actuator/health` | CB state (Task 7) |

---

## Troubleshooting

**`UnsupportedOperationException: TODO Task N`**
→ The task is not implemented yet. Read the Javadoc in the indicated file.

**gRPC: `StatusRuntimeException: UNAVAILABLE`**
→ inventory-service is not running or gRPC port 9090 is blocked.
→ Check: `curl http://localhost:8083/actuator/health`

**Kafka consumer not receiving messages**
→ Check `auto-offset-reset: earliest` in application.yml.
→ Check that groupId in `@KafkaListener` matches what's expected.
→ Verify topic exists in Kafka UI (http://localhost:9093).

**`@CircuitBreaker` has no effect (Task 7)**
→ `spring-boot-starter-aop` must be on the classpath (it is — check pom.xml).
→ The annotation must be on a Spring bean method called from *outside* the bean (AOP limitation).
→ The annotation line must be uncommented.

**SQLite: `SQLITE_BUSY: The database file is locked`**
→ Only one JVM per service. Make sure you don't have duplicate instances of the same service.

**Nginx: `502 Bad Gateway`**
→ Task 6 upstream is not configured, OR order-service instances are not running.
→ Fill in `nginx.conf`, then: `docker compose restart nginx`

**Order status stays `PENDING` after 10 seconds**
→ Task 3 (payment-service consumer) not implemented, or `@KafkaListener` annotation missing.
→ Check payment-service terminal for errors.

---

## Reference: user-service

`user-service` is fully implemented and works immediately. Read its source code to understand:
- How `@RestController` + service layer + JPA repository fits together
- How DTOs decouple the API from JPA entities
- How SQLite is configured (same config used in all services)

Key files:
- `user-service/src/main/java/.../controller/UserController.java`
- `user-service/src/main/java/.../service/UserDomainService.java`
- `user-service/src/main/resources/application.yml`
