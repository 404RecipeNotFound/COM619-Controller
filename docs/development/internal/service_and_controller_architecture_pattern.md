# Service & Controller Architecture Pattern

This document defines the standard architectural pattern for structuring REST controllers, service interfaces, mock/live service implementations, and shared domain policies.

---

## 1. Package & Component Structure

Each feature or domain should be organized across the following layers:

- **`controllers`**: REST endpoints (`<Domain>Controller`).
- **`service`**: Service contracts (`<Domain>ServiceInterface`).
- **`service.impl.mock`**: In-memory mock implementations (`Mock<Domain>Service`) for local/test environments.
- **`service.impl.live`**: Production/database-backed implementations (`<Domain>Service`) for live environments.
- **`policy`**: Shared application-level business rules and constants (`<Domain>Policy`).
- **`dto`**: Immutable request and response objects (`Create<Domain>Request`, `Update<Domain>Request`, `<Domain>Dto`).

---

## 2. Controller Layer (`controllers`)

Controllers act as the HTTP boundary. They handle routing, authentication extraction, basic request validation, and HTTP status mapping, while delegating all business logic to the service interface.

### Key Conventions
- **Dependency Injection**: Always inject `<Domain>ServiceInterface` via constructor injection—never a concrete `mock` or `live` class.
- **Security**:
  - Annotate the controller with `@PreAuthorize("isAuthenticated()")` (or more specific role checks as needed).
  - Extract the current user's ID using `@AuthenticationPrincipal(expression = "id") UUID currentUserId`.
  - Include a `requireAuthenticated(UUID currentUserId)` guard that throws `ResponseStatusException(HttpStatus.UNAUTHORIZED)` if `currentUserId` is `null`.
- **Input Validation**:
  - Perform basic syntactic checks in the controller (e.g., `request == null`, blank strings, or empty `PATCH` payloads with nothing to update) and throw `ResponseStatusException(HttpStatus.BAD_REQUEST, "...")`.
  - Do **not** perform database lookups, ownership checks, or business rule validation in the controller.
- **HTTP Status Codes**:
  - `GET`: `200 OK` (default)
  - `POST`: `@ResponseStatus(HttpStatus.CREATED)` (`201`)
  - `PATCH` / `PUT`: `200 OK` (default)
  - `DELETE`: `@ResponseStatus(HttpStatus.NO_CONTENT)` (`204`)

---

## 3. Service Interface (`service`)

The interface defines the contract between the controller and the underlying implementation.

- **Naming**: `<Domain>ServiceInterface`
- **Signatures**:
  - Pass `currentUserId` (`UUID`) explicitly to any method that requires ownership checks, visibility checks, or audit attribution.
  - Accept and return DTOs (`<Domain>Dto`, `Create<Domain>Request`, `Update<Domain>Request`), never JPA entities.

---

## 4. Dual Implementation Pattern (`mock` vs. `live`)

Every service interface has two implementations toggled via the `app.test-data.enabled` configuration property.

### A. Mock Service (`service.impl.mock`)
Used when `app.test-data.enabled=true`.

- **Annotations**:
  ```java
  @Service
  @ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
  ```
- **Storage**: Use thread-safe in-memory collections (e.g., `ConcurrentHashMap`) paired with private Java `record`s to represent stored entities.
- **Seeding**: Call a `seedTestData()` method in the constructor to populate deterministic sample data.
- **Parity**: Must enforce the same `ResponseStatusException` error codes (`404`, `403`, `400`, `409`) and shared `<Domain>Policy` rules as the live service.

### B. Live Service (`service.impl.live`)
Used by default when `app.test-data.enabled=false` or omitted.

- **Annotations**:
  ```java
  @Service
  @ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
  @Transactional(readOnly = true)
  ```
- **Transactions**:
  - Keep `@Transactional(readOnly = true)` at the class level for all read operations.
  - Annotate mutating methods (`add*`, `update*`, `delete*`, `set*`) with `@Transactional`.
- **Responsibilities**:
  1. Load target entities via Spring Data repositories (`404 NOT_FOUND` if missing).
  2. Verify visibility/ownership against `currentUserId` (`403 FORBIDDEN` if unauthorized).
  3. Enforce application-level policies (`400 BAD_REQUEST` or `409 CONFLICT`).
  4. Persist changes and map entities to `<Domain>Dto`.

---

## 5. Shared Policy Layer (`policy`)

Application-level rules that are not enforced by database constraints (such as maximum item limits, thresholds, or feature-specific caps) should live in a dedicated policy class.

- **Naming**: `<Domain>Policy`
- **Structure**: `public final class` with a `private` constructor and `public static final` constants.
- **Purpose**: Referenced by both `Mock<Domain>Service` and `<Domain>Service` (live) so business constraints remain identical across environments.

---

## 6. Error Handling Contract

Both `mock` and `live` services use Spring's `ResponseStatusException` to communicate domain errors back to the HTTP layer consistently:

| Status Code | When to Use |
| :--- | :--- |
| `400 Bad Request` | Invalid state or rule violation (e.g., invalid parent reference, blank input). |
| `401 Unauthorized` | Missing or unauthenticated `currentUserId`. |
| `403 Forbidden` | Authenticated user lacks ownership or permission for the target resource. |
| `404 Not Found` | Target resource (or parent resource) does not exist. |
| `409 Conflict` | Action violates an application-level policy limit (e.g., max pinned items reached). |