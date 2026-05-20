# Паттерны коммуникации микросервисов — Учебный проект

Практический каркас для освоения межсервисного взаимодействия в стеке Java/Spring Boot.
Проект компилируется и запускается, но все пути коммуникации нарушены, пока вы не реализуете TODO.

---

## Чему вы научитесь

| Паттерн | Технологии | Задача |
|---|---|---|
| Синхронный RPC | gRPC + Protocol Buffers | Задача 1 |
| Асинхронная публикация событий | Apache Kafka producer | Задача 2 |
| Асинхронное потребление событий | Kafka consumer + цепь | Задача 3 |
| Мульти-топик потребитель | Kafka `@KafkaListener` | Задача 4 |
| Цикл обратной связи событий | Kafka consumer chain | Задача 5 |
| Инфраструктурный LB | Nginx upstream config | Задача 6 |
| Отказоустойчивость | Resilience4j circuit breaker | Задача 7 |

---

## Архитектура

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
    │    :8086     │    │   (Задача 6)      │   │  service     │
    │  [pre-built] │    └────────┬──────────┘   │  REST :8083  │
    └──────────────┘             │ HTTP         │  gRPC :9090  │
                          ┌──────┴──────┐       │  [pre-built] │
                          │             │       └──────▲───────┘
                   order- │      order- │              │ gRPC (Задача 1)
                   service│      service│              │
                    :8081 │       :8082 │◄─────────────┘
                          └──────┬──────┘
                                 │
                    Kafka topic: order.placed  (Задача 2)
                                 │
                    ┌────────────┼────────────┐
                    ▼                         ▼
          ┌──────────────────┐    ┌─────────────────────┐
          │  payment-service │    │ notification-service │
          │      :8084       │    │        :8085         │
          │  (TODO Задача 3) │    │   (TODO Задача 4)   │
          └────────┬─────────┘    └─────────────────────┘
                   │
          Kafka topic: payment.completed  (Задача 3)
                   │
          ┌────────┴──────────────────────────┐
          ▼                                   ▼
   order-service                   notification-service
   (TODO Задача 5)                 (TODO Задача 4b)
   updates Order status
```

---

## Необходимые компоненты

- Java 17+ (`java -version`)
- Maven 3.9+ (`mvn -version`)
- Docker Desktop (`docker info`)

Необходимые порты (должны быть свободны перед запуском):

| Порт | Сервис |
|------|--------|
| 2181 | Zookeeper |
| 9092 | Kafka |
| 9093 | Kafka UI |
| 8080 | API Gateway |
| 8081 | Order Service инстанс 1 |
| 8082 | Order Service инстанс 2 |
| 8083 | Inventory Service (REST) |
| 8084 | Payment Service |
| 8085 | Notification Service |
| 8086 | User Service |
| 8090 | Nginx |
| 9090 | Inventory Service (gRPC) |

---

## Быстрый старт

### Шаг 1 — Запустите инфраструктуру
```bash
docker compose up -d
# Подождите ~15 секунд, пока Kafka станет готова
# Kafka UI: http://localhost:9093
```

### Шаг 2 — Соберите проект
```bash
# Сначала соберите shared-proto (генерирует gRPC stub из inventory.proto)
mvn install -pl shared-proto

# Соберите всё (должно успешно компилироваться даже с TODO — они выбросят ошибку в runtime)
mvn package -DskipTests
```

### Шаг 3 — Запустите каждый сервис в отдельном терминале

Откройте 7 окон терминала и выполните по одной команде в каждом:

```bash
# Терминал 1 — User Service (справочная реализация, работает сразу)
cd user-service && mvn spring-boot:run

# Терминал 2 — Inventory Service (gRPC сервер, работает сразу)
cd inventory-service && mvn spring-boot:run

# Терминал 3 — Order Service инстанс 1
cd order-service && SERVER_PORT=8081 mvn spring-boot:run

# Терминал 4 — Order Service инстанс 2 (для демонстрации балансировки нагрузки)
cd order-service && SERVER_PORT=8082 mvn spring-boot:run

# Терминал 5 — Payment Service
cd payment-service && mvn spring-boot:run

# Терминал 6 — Notification Service
cd notification-service && mvn spring-boot:run

# Терминал 7 — API Gateway (запустите в последнюю очередь)
cd api-gateway && mvn spring-boot:run
```

### Шаг 4 — Запустите verify.sh чтобы увидеть что сломано
```bash
./verify.sh
```

Вы увидите что Задачи 1–3 не работают. Это ожидаемо — начните реализовывать!

---

## Почему проект пока не работает

Все пути коммуникации между сервисами выбрасывают `UnsupportedOperationException` пока вы не реализуете методы TODO. Сервисы запускаются нормально, REST endpoint'ы отвечают, SQLite базы создаются — только межсервисная коммуникация отсутствует.

**user-service** полностью работает из коробки. Используйте его как справочную реализацию.

Попробуйте это сразу после запуска всех сервисов:
```bash
# Это работает (user-service уже готов):
curl -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","email":"alice@example.com"}'

# Это не работает с UnsupportedOperationException (Задача 1 не реализована):
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":2,"userId":"user-1"}'
```

---

## Задачи

Реализуйте в этом порядке: **1 → 2 → 3 → 5 → 4 → 7 → 6**

---

### Задача 1 — gRPC клиент
**Файл**: `order-service/src/main/java/com/example/ecommerce/order/service/InventoryGrpcClient.java`

**Что**: Реализуйте `checkAndReserve()` — создайте объект proto request и вызовите blocking stub.

**Как**:
```java
CheckAndReserveRequest request = CheckAndReserveRequest.newBuilder()
    .setProductId(productId)
    .setQuantity(quantity)
    .setOrderId(orderId)
    .build();
return inventoryStub.checkAndReserve(request);
```

**Проверка**:
```bash
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":2,"userId":"u1"}'
# Ожидаемо: {"id":"...","status":"PENDING",...}  (но всё равно не сработает на Задаче 2)

# Проверьте что инвентарь был уменьшен:
curl http://localhost:8083/api/inventory/PROD-001
# availableStock должен уменьшиться на 2
```

**Учитесь**: Protocol Buffers builder pattern, gRPC blocking stubs, `@GrpcClient` injection.

---

### Задача 2 — Kafka продюсер
**Файл**: `order-service/src/main/java/com/example/ecommerce/order/messaging/OrderEventProducer.java`

**Что**: Опубликуйте `OrderPlacedEvent` в Kafka топик `order.placed`.

**Как**:
```java
kafkaTemplate.send(KafkaTopics.ORDER_PLACED, event.getOrderId(), event)
    .whenComplete((result, ex) -> {
        if (ex != null) log.error("Publish failed: {}", ex.getMessage());
        else log.info("Published to partition {}", result.getRecordMetadata().partition());
    });
```

**Проверка**:
- Откройте Kafka UI: http://localhost:9093 → Topics → `order.placed` → Messages
- Создайте заказ — сообщение должно появиться в течение 1 секунды.
- `curl -X POST http://localhost:8080/api/orders ...` — теперь возвращает `{"status":"PENDING"}` успешно

**Учитесь**: `KafkaTemplate.send()`, message keys (почему orderId используется как ключ), partition assignment.

---

### Задача 3 — Kafka потребитель + продюсер (Payment Service)
**Файл**: `payment-service/src/main/java/com/example/ecommerce/payment/messaging/OrderEventConsumer.java`

**Что**: Добавьте `@KafkaListener` чтобы потреблять `order.placed`, обработать платёж, опубликовать `payment.completed`.

**Как**:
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

**Проверка**:
- Kafka UI → `payment.completed` топик — сообщения должны появиться после создания заказа
- `curl http://localhost:8084/api/payments/by-order/{orderId}` — запись платежа существует

**Учитесь**: `@KafkaListener`, consumer groups, цепочка продюсеров внутри потребителей.

---

### Задача 4 — Мульти-топик потребитель (Notification Service)
**Файл**: `notification-service/src/main/java/com/example/ecommerce/notification/messaging/NotificationEventConsumer.java`

**Что**: Добавьте два метода `@KafkaListener` — по одному для каждого топика — которые выполняют логирование уведомлений.

**Важно**: Каждому методу нужен свой параметр `containerFactory` (смотрите `KafkaConsumerConfig.java`).

**Как**:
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

**Проверка**: Проверьте терминал notification-service на наличие `══` граничных строк уведомлений.

**Учитесь**: Несколько `@KafkaListener` в одном классе, пользовательский `ConcurrentKafkaListenerContainerFactory` для разных типов событий.

---

### Задача 5 — Потребитель обратной связи (Order Service)
**Файл**: `order-service/src/main/java/com/example/ecommerce/order/service/PaymentEventConsumer.java`

**Что**: Потребляйте `payment.completed` и обновите статус Order на `PAYMENT_CONFIRMED` или `PAYMENT_FAILED`.

**Как**:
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

**Проверка**:
```bash
# Создайте заказ, подождите ~3 секунды, затем проверьте статус:
ORDER_ID=$(curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":1}' | python3 -c "import sys,json;print(json.load(sys.stdin)['id'])")

sleep 4

curl http://localhost:8080/api/orders/$ORDER_ID
# Ожидаемо: "status":"PAYMENT_CONFIRMED"
```

**Учитесь**: Consumer groups (разный groupId = независимая копия сообщений), event-driven обновления состояния.

---

### Задача 6 — Nginx балансировка нагрузки
**Файл**: `nginx/nginx.conf`

**Что**: Заполните блок `upstream order_service_cluster` двумя адресами order-service.

**Как**:
```nginx
upstream order_service_cluster {
    server host.docker.internal:8081;
    server host.docker.internal:8082;
}
```

После редактирования перезагрузите Nginx:
```bash
docker compose restart nginx
```

**Проверка**:
```bash
# Отправьте 6 запросов и смотрите оба терминала order-service:
for i in $(seq 1 6); do
  curl -s http://localhost:8090/api/orders > /dev/null
  echo "Request $i sent"
done
# Оба терминала (8081 и 8082) должны показывать входящие запросы
```

Опциональные расширения:
- Замените default round-robin на `least_conn;` — сравните поведение под нагрузкой
- Добавьте `max_fails=3 fail_timeout=30s` к каждому серверу для passive health checking
- Остановите один инстанс — наблюдайте как Nginx автоматически маршрутизирует на другой

**Учитесь**: Nginx upstream config, алгоритмы балансировки нагрузки, `host.docker.internal` для host-to-container networking.

---

### Задача 7 — Circuit Breaker

**Что**: Добавьте Resilience4j circuit breaker чтобы защитить вызов `inventory-service`.
Когда inventory-service недоступен, заказы должны упасть быстро с чистой ошибкой — не зависнув до timeout.

**Подсказки**:
- Resilience4j уже в classpath (`resilience4j-spring-boot3` + `spring-boot-starter-aop`)
- Конфиг circuit breaker уже в `application.yml` под `resilience4j.circuitbreaker.instances.inventoryService`
- Метод fallback `checkAndReserveFallback` уже существует в `InventoryGrpcClient` — его сигнатура показывает как Resilience4j ожидает fallback'и
- Выясните: какой метод делает внешний вызов? Какая аннотация на него? Какие параметры нужны аннотации?

**Тест**:
1. Запустите все сервисы нормально — заказы должны работать
2. Остановите inventory-service (Ctrl+C в его терминале)
3. Создайте 10+ заказов — смотрите как circuit breaker откроется (запросы падают быстро с fallback сообщением вместо timeout)
4. Перезапустите inventory-service — circuit переходит в half-open, затем closed

**Проверка**:
```bash
# С остановленным inventory-service:
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":"PROD-001","quantity":1}'
# Ожидаемо: {"message":"Inventory service unavailable (circuit open): ..."}
# НЕ timeout и НЕ 500 ошибка

# Проверьте состояние circuit:
curl http://localhost:8081/actuator/health | python3 -m json.tool | grep -A5 inventoryService
```

**Учитесь**: Circuit breaker паттерн, Resilience4j `@CircuitBreaker`, fallback методы, AOP-based аннотации.

---

## Запуск полной проверки

После завершения всех задач:
```bash
./verify.sh
```

Ожидаемый результат:
```
═══ Инфраструктура ═══
[PASS] Kafka UI доступна
[PASS] Nginx доступен

═══ User Service (REST базовый — уже готов) ═══
[PASS] Создать пользователя через gateway → пользователь создан

═══ Inventory Service (REST просмотр запасов — уже готов) ═══
[PASS] PROD-001 запасы видны: availableStock=94

═══ Задача 1 + 2 — Создание заказа (gRPC + Kafka producer) ═══
[PASS] Заказ создан с status=PENDING (Задачи 1+2 работают)

═══ Задача 3 + 5 — Kafka consumer цепь (payment flow) ═══
[PASS] Статус заказа обновлён на PAYMENT_CONFIRMED (Задачи 3+5 работают)
[PASS] Запись платежа создана в payment-service (Задача 3 работает)

═══ Задача 4 — Notification Service (ручная проверка) ═══
[SKIP] Notification Service — проверьте вручную в терминале

═══ Задача 6 — Nginx балансировка нагрузки ═══
[PASS] Все 6 Nginx запросов вернули 200 (Задача 6 инфраструктура работает)

═══ Задача 7 — Circuit Breaker ═══
[PASS] Circuit breaker fallback активен (Задача 7 работает)

════════════════════════════════════════════════════
 Результаты: 9 пройдено  0 не пройдено  1 пропущено
════════════════════════════════════════════════════
```

---

## Полезные endpoint'ы

| Сервис | URL | Назначение |
|---|---|---|
| API Gateway | `http://localhost:8080/api/orders` | Точка входа для заказов |
| API Gateway | `http://localhost:8080/api/users` | Точка входа для пользователей |
| Nginx | `http://localhost:8090/api/orders` | Прямой LB endpoint (Задача 6) |
| Inventory REST | `http://localhost:8083/api/inventory` | Проверить уровни запасов |
| Payment REST | `http://localhost:8084/api/payments` | Проверить записи платежей |
| Kafka UI | `http://localhost:9093` | Просмотр топиков + сообщений |
| Circuit Breaker health | `http://localhost:8081/actuator/health` | CB состояние (Задача 7) |

---

## Решение проблем

**`UnsupportedOperationException: TODO Task N`**
→ Задача ещё не реализована. Прочитайте Javadoc в указанном файле.

**gRPC: `StatusRuntimeException: UNAVAILABLE`**
→ inventory-service не запущен или gRPC порт 9090 заблокирован.
→ Проверьте: `curl http://localhost:8083/actuator/health`

**Kafka потребитель не получает сообщения**
→ Проверьте `auto-offset-reset: earliest` в application.yml.
→ Проверьте что groupId в `@KafkaListener` совпадает с ожидаемым.
→ Проверьте что топик существует в Kafka UI (http://localhost:9093).

**`@CircuitBreaker` не работает (Задача 7)**
→ `spring-boot-starter-aop` должен быть в classpath (он есть — проверьте pom.xml).
→ Аннотация должна быть на методе Spring bean вызываемом *извне* bean (AOP ограничение).
→ Строка аннотации должна быть без комментариев.

**SQLite: `SQLITE_BUSY: The database file is locked`**
→ Только один JVM на сервис. Убедитесь что у вас нет дублирующихся инстансов одного сервиса.

**Nginx: `502 Bad Gateway`**
→ Задача 6 upstream не настроена, ИЛИ инстансы order-service не запущены.
→ Заполните `nginx.conf`, затем: `docker compose restart nginx`

**Статус заказа остаётся `PENDING` после 10 секунд**
→ Задача 3 (payment-service потребитель) не реализована, или отсутствует аннотация `@KafkaListener`.
→ Проверьте терминал payment-service на ошибки.

---

## Справка: user-service

`user-service` полностью реализован и работает сразу. Прочитайте его исходный код чтобы понять:
- Как `@RestController` + service layer + JPA repository подходят друг другу
- Как DTO отделяют API от JPA сущностей
- Как настраивается SQLite (та же конфигурация используется во всех сервисах)

Ключевые файлы:
- `user-service/src/main/java/.../controller/UserController.java`
- `user-service/src/main/java/.../service/UserDomainService.java`
- `user-service/src/main/resources/application.yml`
