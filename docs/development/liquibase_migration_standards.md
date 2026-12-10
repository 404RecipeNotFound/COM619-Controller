# Liquibase Migration Standards

This document defines the standard conventions, file structures, and naming patterns for adding database migrations using Liquibase. Following these guidelines ensures consistency, readability, and maintainability across all schema changes.

---

## 1. Directory Structure

All Liquibase files should be organized under a root changelog directory, with individual migration files placed in a `changelogs/` subdirectory and seed data in a `changelogs/data/` subdirectory.

```text
db/
├── db.changelog-master.xml
└── changelogs/
    ├── 001-create-products-table.xml
    ├── 002-create-orders-table.xml
    ├── 003-seed-categories-from-csv.xml
    └── data/
        └── categories.csv
```

### Master Changelog (`db.changelog-master.xml`)
The master changelog should **not** contain `changeSet` blocks directly. Instead, it must use `<includeAll>` to automatically load all migration files in order from the `changelogs/` directory.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
    http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">

    <includeAll path="changelogs/" relativeToChangelogFile="true"/>

</databaseChangeLog>
```

---

## 2. File Naming & ChangeSet Conventions

* **File Naming:** Use a three-digit zero-padded sequence number followed by a kebab-case description of the change:
  `NNN-action-target.xml` (e.g., `001-create-products-table.xml`, `002-add-status-to-orders.xml`).
* **ChangeSet ID:** The `id` attribute of the `<changeSet>` must match the filename (without the `.xml` extension).
* **Author:** Use a consistent, standardized `author` attribute (e.g., `author="liquibase"` or your team's designated service/team identifier).
* **One ChangeSet per File:** Keep each migration file focused on a single logical change.

```xml
<changeSet id="001-create-products-table" author="liquibase">
    <!-- Migration operations go here -->
</changeSet>
```

---

## 3. Table & Column Standards

### Standard Columns
Every core entity table should include the following standard columns:
1. **`id`**: `BIGINT` with `autoIncrement="true"`, serving as the internal primary key.
2. **`uuid`**: `UUID` with `nullable="false"` and a `unique="true"` constraint, serving as the external lookup identifier.
3. **`created_at`**: `TIMESTAMP` with `defaultValueComputed="CURRENT_TIMESTAMP"` and `nullable="false"` (where auditing creation time is relevant).

### Documentation (`remarks`)
* **Tables:** Always include a `remarks` attribute on `<createTable>` summarizing the table's purpose.
* **Columns:** Include a `remarks` attribute on `<column>` elements to document what the field represents, especially for foreign keys, enums, or non-obvious fields.

### Data Types
Use standard, database-agnostic Liquibase data types:
* Identifiers: `BIGINT`, `UUID`
* Strings: `VARCHAR(255)` for bounded strings, `TEXT` for unbounded text
* Numbers: `INT`, `BIGINT`, `FLOAT`
* Booleans: `BOOLEAN` (with `defaultValueBoolean="true"` or `"false"`)
* Binary: `BLOB`
* Timestamps: `TIMESTAMP`

---

## 4. Constraint Naming Conventions

All constraints **must** be explicitly named rather than relying on database-generated names. This makes debugging, rollbacks, and future migrations predictable.

| Constraint Type | Naming Pattern | Example |
| :--- | :--- | :--- |
| **Primary Key** | `pk_{table_name}_{column_name}` | `pk_products_id` |
| **Unique Constraint** | `uq_{table_name}_{column_name}` | `uq_products_uuid` |
| **Composite Unique** | `uq_{table_name}_{col1}_{col2}` | `uq_order_items_order_product` |
| **Foreign Key** | `fk_{table_name}_{column_name}` | `fk_orders_customer_id` |

---

## 5. Standard Templates

### Creating a Table
```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
        xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
        xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
        xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
        http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">

    <changeSet id="001-create-products-table" author="liquibase">
        <createTable tableName="products" remarks="Catalog of available products">
            <column name="id" type="BIGINT" autoIncrement="true">
                <constraints primaryKey="true" primaryKeyName="pk_products_id" nullable="false"/>
            </column>
            <column name="uuid" type="UUID" remarks="External lookup identifier">
                <constraints nullable="false" unique="true" uniqueConstraintName="uq_products_uuid"/>
            </column>
            <column name="name" type="VARCHAR(255)" remarks="Product display name">
                <constraints nullable="false"/>
            </column>
            <column name="description" type="TEXT" remarks="Detailed product description">
                <constraints nullable="true"/>
            </column>
            <column name="is_active" type="BOOLEAN" defaultValueBoolean="true" remarks="Whether the product is available for purchase">
                <constraints nullable="false"/>
            </column>
            <column name="created_at" type="TIMESTAMP" defaultValueComputed="CURRENT_TIMESTAMP">
                <constraints nullable="false"/>
            </column>
        </createTable>
    </changeSet>

</databaseChangeLog>
```

### Creating a Join Table with Foreign Keys & Composite Unique Constraint
```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
        xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
        xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
        xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
        http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">

    <changeSet id="002-create-order-items-table" author="liquibase">
        <createTable tableName="order_items" remarks="Join table linking orders to products">
            <column name="id" type="BIGINT" autoIncrement="true">
                <constraints primaryKey="true" primaryKeyName="pk_order_items_id" nullable="false"/>
            </column>
            <column name="uuid" type="UUID" remarks="External lookup identifier">
                <constraints nullable="false" unique="true" uniqueConstraintName="uq_order_items_uuid"/>
            </column>
            <column name="order_id" type="BIGINT" remarks="Foreign key to orders">
                <constraints nullable="false"
                             foreignKeyName="fk_order_items_order_id"
                             referencedTableName="orders"
                             referencedColumnNames="id"/>
            </column>
            <column name="product_id" type="BIGINT" remarks="Foreign key to products">
                <constraints nullable="false"
                             foreignKeyName="fk_order_items_product_id"
                             referencedTableName="products"
                             referencedColumnNames="id"/>
            </column>
        </createTable>

        <addUniqueConstraint tableName="order_items"
                             columnNames="order_id, product_id"
                             constraintName="uq_order_items_order_product"/>
    </changeSet>

</databaseChangeLog>
```

### Seeding Data from CSV
Use `<loadData>` with `relativeToChangelogFile="true"` to seed reference or lookup tables from CSV files stored in `changelogs/data/`. Explicitly map each column's `name` and `type` (`NUMERIC`, `UUID`, `STRING`, `BOOLEAN`).

```xml
<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
        xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
        xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
        xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
        http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">

    <changeSet id="003-seed-categories-from-csv" author="liquibase">
        <loadData file="data/categories.csv"
                  relativeToChangelogFile="true"
                  tableName="categories"
                  separator=","
                  quotchar='"'>
            <column name="id" type="NUMERIC"/>
            <column name="uuid" type="UUID"/>
            <column name="name" type="STRING"/>
            <column name="description" type="STRING"/>
        </loadData>
    </changeSet>

</databaseChangeLog>
```

---

## 6. Best Practices Checklist

* [ ] **Never edit an already-applied migration.** Always create a new numbered changelog file to modify existing tables or data.
* [ ] **Verify sequence numbers** before committing to avoid numbering collisions with other branches.
* [ ] **Explicitly name all constraints** (`pk_`, `uq_`, `fk_`).
* [ ] **Include `remarks`** on all new tables and columns.
* [ ] **Test migrations** against a clean local database before opening a pull request.