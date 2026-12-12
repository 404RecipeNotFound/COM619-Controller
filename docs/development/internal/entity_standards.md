# JPA Entity Standards

This document defines the standard conventions, Lombok usage, and mapping patterns for JPA entities. Following these guidelines ensures consistent database mapping, safe lazy loading, and predictable `equals`/`hashCode` behavior.

## 1. Package & Naming Conventions

* **Package:** Place all entity classes in the `entity` package (e.g., `com.example.app.entity`).
* **Class Naming:** Use `PascalCase` matching the domain concept (e.g., `Product`, `Order`, `OrderItem`).
* **Table & Column Naming:** Use `snake_case` for all `@Table(name = "...")` and `@Column(name = "...")` definitions.
* **Schema:** Explicitly specify the `schema` attribute on `@Table` (e.g., `@Table(name = "products", schema = "store")`).

## 2. Lombok Standards

To avoid common JPA pitfalls (such as `LazyInitializationException` or infinite recursion in bidirectional relationships), follow these Lombok rules:

* **Simple Standalone Entities** (no relationships or `@Lob` fields):
  * Use `@Data` and `@NoArgsConstructor`.
* **Relational or `@Lob` Entities** (recommended default):
  * Use `@Getter`, `@Setter`, and `@NoArgsConstructor`.
  * Use `@EqualsAndHashCode(onlyExplicitlyIncluded = true)` and include **only** `id` and `uuid` with `@EqualsAndHashCode.Include`.
  * Use `@ToString(exclude = {...})` to exclude lazy-loaded relationships and `@Lob` fields.

## 3. Standard Fields & Lifecycle

Every entity should include:

1. **`id`**:
   * `@Id`
   * `@GeneratedValue(strategy = GenerationType.IDENTITY)`
   * `@Column(name = "id", nullable = false)`
2. **`uuid`**:
   * `@Setter(AccessLevel.NONE)` (prevents external mutation)
   * `@Column(name = "uuid", nullable = false, unique = true, updatable = false)`
   * Initialized inline: `private UUID uuid = UUID.randomUUID();`
   * Guarded by a `@PrePersist` lifecycle hook:
     ```java
     @PrePersist
     private void ensureUuid() {
         if (uuid == null) {
             uuid = UUID.randomUUID();
         }
     }
     ```
3. **`createdAt`** (when auditing creation time):
   * `@Column(name = "created_at", nullable = false, insertable = false, updatable = false)`
   * `private LocalDateTime createdAt;`

## 4. Relationships & Constraints

* **Lazy Fetching:** Always use `fetch = FetchType.LAZY` on `@ManyToOne` relationships.
* **Foreign Keys:** Explicitly define `@JoinColumn(name = "<entity>_id", nullable = false)` (or `nullable = true` if optional).
* **Unique Constraints:** Define composite unique constraints on `@Table` using `@UniqueConstraint(name = "uq_<table>_<col1>_<col2>", columnNames = {"...", "..."})`.
* **Large Data:** Use `columnDefinition = "TEXT"` for unbounded strings and `@Lob` for `byte[]` fields.

## 5. Standard Templates

### Simple Standalone Entity

```java
package com.example.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "categories", schema = "store")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;

    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
```

### Relational Entity with Composite Unique Constraint

```java
package com.example.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "order")
@Entity
@Table(
        name = "order_items",
        schema = "store",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_order_items_order_position",
                        columnNames = {"order_id", "position"}
                )
        }
)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false)
    private Long id;

    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Include
    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "notes", columnDefinition = "TEXT", nullable = true)
    private String notes;

    @Column(name = "position", nullable = false)
    private Integer position;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
```

## 6. Best Practices Checklist

* [ ] **Include `id` and `uuid`** with `@PrePersist` UUID fallback on every entity.
* [ ] **Use `FetchType.LAZY`** on all `@ManyToOne` associations.
* [ ] **Exclude relationships and `@Lob` fields** from `@ToString` and `@EqualsAndHashCode`.
* [ ] **Explicitly name** all tables, schemas, columns, and unique constraints.