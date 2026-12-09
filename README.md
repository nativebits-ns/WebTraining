# E-Commerce Order Processing

## 1. Start RabbitMQ

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

## 2. Run the application

```bash
gradle bootRun
```

## 3. Trigger the API

**Electronics order** (Inventory + Analytics both process it):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"category":"electronics","quantity":2}'
```
Console:
```
Inventory Service: reserved 2 x electronics for order <id>
Analytics Service: Recording high-value electronics sale for order <id>
```

**Clothing order** (Inventory only; Analytics ignores it):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"category":"clothing","quantity":3}'
```
Console:
```
Inventory Service: reserved 3 x clothing for order <id>
```

**Invalid order** (rejected, routed to the DLX, logged by the Error Logger):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"category":"clothing","quantity":-5}'
```
Console:
```
Inventory Service: invalid quantity for order <id>, rejecting
Error Logger: Invalid order <id> routed to DLX
```