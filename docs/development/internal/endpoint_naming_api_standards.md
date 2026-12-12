# Endpoint Naming & API Standards

This document defines the standard conventions for RESTful endpoint paths, HTTP methods, path variables, and controller structure. Following these guidelines ensures a clean, predictable, and consistent API surface.

## 1. URL & Path Conventions

* **Global `/api/v1` Prefix:** Every `@RestController` is served under `/api/v1`, applied once in `config/WebConfig.java`. Controllers declare only their resource path (e.g. `@RequestMapping("/recipe")` → `/api/v1/recipe`); never repeat the prefix in a controller. Security matchers in `SecurityConfig` use the full path, prefix included.

* **Lowercase & Kebab-Case:** All URL path segments must be lowercase. Multi-word segments must use `kebab-case` (e.g., `/profile-picture`, `/order-items`).
* **Resource-Oriented Nouns:** Use nouns rather than verbs in endpoint paths. Let the HTTP method (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) express the action.
* **Singular vs. Plural:**
  * Use **singular** for context-scoped or parent-level resources (e.g., `/account`, `/order/{orderUuid}/notes`).
  * Use **plural** for sub-collections and list endpoints (e.g., `/tiles`, `/comments`, `/items`).
* **Nested Resources:** Express ownership or parent-child relationships using `/{parent}/{parentUuid}/{subresource}`:
  * Collection: `/{parent}/{parentUuid}/{subresource}` (e.g., `/order/{orderUuid}/items`)
  * Specific item: `/{parent}/{parentUuid}/{subresource}/{itemUuid}` (e.g., `/order/{orderUuid}/items/{itemUuid}`)

## 2. Path Variables & Identifiers

* **Always use `UUID`:** Never expose internal database `Long` IDs in URLs.
* **Naming:**
  * Use `{uuid}` when referring to the controller's primary resource (e.g., `GET /product/{uuid}`).
  * Use `{<entity>Uuid}` when nesting resources to avoid ambiguity (e.g., `/order/{orderUuid}/items/{itemUuid}`).

## 3. HTTP Methods & Status Codes

| Operation | HTTP Method | Path Pattern | Response Status |
| :--- | :--- | :--- | :--- |
| **List / Paginate** | `GET` | `/<resource>` or `/<subresource>` | `200 OK` |
| **Get Single** | `GET` | `/{uuid}` | `200 OK` |
| **Create** | `POST` | `/` (base path) | `201 Created` (`@ResponseStatus(HttpStatus.CREATED)`) |
| **Full Update** | `PUT` | `/` or `/{uuid}` | `200 OK` |
| **Partial Update** | `PATCH` | `/{uuid}` | `200 OK` |
| **Delete** | `DELETE` | `/{uuid}` | `204 No Content` (`@ResponseStatus(HttpStatus.NO_CONTENT)`) |

### Pagination

List endpoints that support lazy loading or large datasets should accept `page` and `size` query parameters and return a Spring `Page<...Dto>`:

```java
@GetMapping("/items")
public Page<ProductTileDto> getProductTiles(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "100") int size
) {
    Pageable pageable = PageRequest.of(page, size);
    // ...
}
```

### File Uploads

Separate binary/file uploads into their own `PUT` or `POST` sub-resource endpoint using `consumes = MediaType.MULTIPART_FORM_DATA_VALUE` and `@RequestPart`:

```java
@PutMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public CustomerDetailsDto updateAvatar(
        @RequestPart("avatar") MultipartFile avatar,
        @AuthenticationPrincipal(expression = "id") UUID currentUserId
) {
    // ...
}
```

## 4. Security & Authentication

* **Controller-Level Guard:** Apply `@PreAuthorize("isAuthenticated()")` at the class level for all protected controllers. Omit it for public/guest controllers.
* **Current User Resolution:** Always resolve the authenticated user via `@AuthenticationPrincipal(expression = "id") UUID currentUserId`. Never accept a user's UUID in the URL path or request body for actions scoped to the current user.

## 5. Standard Controller Template

```java
package com.example.app.controller;

import com.example.app.controller.dto.dto.order.OrderDetailDto;
import com.example.app.controller.dto.request.order.CreateOrderRequest;
import com.example.app.controller.dto.request.order.UpdateOrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/order")
@PreAuthorize("isAuthenticated()")
public class OrderController {

    @GetMapping("/{uuid}")
    public OrderDetailDto getOrderByUuid(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        // ...
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDetailDto createOrder(
            @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        // ...
    }

    @PutMapping("/{uuid}")
    public OrderDetailDto updateOrder(
            @PathVariable UUID uuid,
            @RequestBody UpdateOrderRequest request,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        // ...
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrderByUuid(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        // ...
    }

    private void requireAuthenticated(UUID currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
```

## 6. Best Practices Checklist

* [ ] **Use lowercase `kebab-case`** for all URL path segments.
* [ ] **Use `UUID` path variables** (`{uuid}` or `{<entity>Uuid}`), never internal numeric IDs.
* [ ] **Match HTTP methods and status codes** (`201 Created` for `POST`, `204 No Content` for `DELETE`).
* [ ] **Resolve the current user** via `@AuthenticationPrincipal(expression = "id")`, never from request parameters.