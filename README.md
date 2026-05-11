# E-Commerce Microservices Backend

This is a Spring Boot microservices-based e-commerce backend.

## Database Setup
Create these MySQL databases before starting:
```sql
CREATE DATABASE user_db;
CREATE DATABASE product_db;
CREATE DATABASE order_db;
CREATE DATABASE notify_db;
```

## Startup Sequence
1. Start MySQL (all 4 databases must exist)
2. Start Kafka on localhost:9092
   Create topics: `order.placed`, `order.confirmed`, `product.updated`, `product.removed`, `notification.dlq`
3. Start `eureka-server` (port 8761) — wait for it to be UP
4. Start `centralized-config` (port 8888) — wait for it to be UP
5. Start in any order (all need Eureka + Config):
   - `login-service` (8081)
   - `product-service` (8082)
   - `order-service` (8083)
   - `notification-service` (8084)
   - `price-service` (8085)
   - `detail-service` (8086)
   - `cart-service` (8087)
6. Start `api-gateway` last (8080)

## API Quick Reference

### Auth
- `POST /auth/register`
- `POST /auth/login` → returns JWT token

### Products
- `GET /v1/products` → list all (JWT required)
- `POST /v1/products` → create (ADMIN only)
- `GET /v1/products/{id}` → get by id (JWT required)
- `GET /v1/products/slug/{slug}` → get by slug (JWT required)
- `PUT /v1/products/{id}` → update (ADMIN only)
- `DELETE /v1/products/{id}` → soft delete (ADMIN only)
- `PATCH /v1/products/{id}/status` → change status (ADMIN only)

### Cart
- `POST /v1/cart/add` → add item to cart (JWT required)
- `GET /v1/cart/{userId}` → get cart (JWT required)
- `PATCH /v1/cart/{userId}/items/{variantId}` → update quantity (JWT required)
- `DELETE /v1/cart/{userId}/items/{variantId}` → remove item (JWT required)
- `DELETE /v1/cart/{userId}/clear` → clear cart (JWT required)
- `POST /v1/cart/{userId}/checkout` → checkout (JWT required)

### Orders
- `POST /v1/orders` → create order (JWT required)
- `GET /v1/orders/{orderId}` → get order (JWT required)
- `GET /v1/orders/user/{userId}` → user's orders (JWT required)
- `PATCH /v1/orders/{orderId}/status` → update status (ADMIN only)
- `DELETE /v1/orders/{orderId}` → cancel order (JWT required)

### Notifications
- `GET /v1/notifications/user/{userId}` → user notifications (JWT required)
- `GET /v1/notifications/status/{status}` → by status (JWT required)
