# DTO & Request Standards

This document defines the standard conventions, package structure, and naming patterns for Data Transfer Objects (DTOs) and Request payloads. Following these guidelines ensures a clean, predictable API contract and keeps related models naturally grouped together.

## 1. Directory & Package Structure

All DTOs and Requests live under a root `dto` package, grouped first by **type** (`dto` vs. `request`) and then by **function/domain** (e.g., `customer`, `order`, `product`).

```text
src/main/java/com/example/app/controller/dto/
├── dto/
│   ├── customer/
│   │   └── CustomerDetailsDto.java
│   ├── order/
│   │   ├── OrderDetailDto.java
│   │   └── OrderItemDto.java
│   └── product/
│       └── ProductSummaryDto.java
└── request/
    ├── customer/
    │   └── UpdateCustomerRequest.java
    ├── order/
    │   ├── CreateOrderRequest.java
    │   └── CreateOrderCommentRequest.java
    └── product/
        └── CreateProductRequest.java
```

## 2. Naming Conventions

* **Response/Read Models (`*Dto`):**
  * Must end with `Dto`.
  * Use nouns describing the entity and level of detail (e.g., `ProductSummaryDto`, `OrderDetailDto`, `CustomerDetailsDto`).
* **Input/Write Models (`*Request`):**
  * Must end with `Request`.
  * Must start with an action verb describing the operation (e.g., `CreateOrderRequest`, `UpdateCustomerRequest`).
* **Field Naming:**
  * Use `camelCase` for all fields.
  * External identifiers must be named `uuid` (or `<entity>Uuid` for foreign references, such as `customerUuid` or `parentCommentUuid`). Never expose internal database `id` fields.

## 3. Implementation Standards

### Use Java `record`
All DTOs and Requests must be implemented as immutable Java `record` types rather than traditional classes with boilerplate getters/setters.

### Standard Field Types
* **Identifiers:** `UUID`
* **Text:** `String`
* **Numbers:** `Long`, `Integer`, `Float` (prefer wrapper types over primitives like `long` or `boolean` when fields may be nullable)
* **Booleans:** `Boolean`
* **Binary Data:** `byte[]`
* **Timestamps:** `Instant` or `LocalDateTime`
* **Collections:** `List<...Dto>` for nested DTO lists

## 4. Standard Templates

### Response DTO (`dto/<function>/*Dto.java`)

```java
package com.example.app.controller.dto.dto.product;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProductDetailDto(
        UUID uuid,
        UUID categoryUuid,
        String name,
        String description,
        Float price,
        Boolean isActive,
        Instant createdAt,
        List<ProductImageDto> images
) {
}
```

### Request Payload (`request/<function>/*Request.java`)

```java
package com.example.app.controller.dto.request.product;

import java.util.UUID;

public record CreateProductRequest(
        UUID categoryUuid,
        String name,
        String description,
        Float price
) {
}
```

## 5. Best Practices Checklist

* [ ] **Place files in the correct package:** `dto.<function>` for responses, `request.<function>` for inputs.
* [ ] **Use `record`:** Do not use mutable classes for DTOs or Requests.
* [ ] **Never expose internal IDs:** Always use `UUID` (`uuid` / `<entity>Uuid`) for external references.
* [ ] **Keep DTOs flat or composed of other `*Dto` records:** Avoid leaking database entities into the controller layer.