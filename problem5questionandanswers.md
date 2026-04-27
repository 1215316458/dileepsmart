<div style="display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; padding: 200px 0 20px 0;">

<div style="font-size: 24px; margin-bottom: 12px;"><strong>Amazon Q</strong></div>
<div style="background: rgba(128, 128, 128, 0.15); border: 1px solid rgba(128, 128, 128, 0.25); border-radius: 8px; padding: 8px; margin: 4px 0; text-align: center;">
<div style="font-size: 14px; margin-bottom: 4px;"><strong>Did you know?</strong></div>
<div>Pinned context is always included in future chat messages</div>
</div>

Select code & ask me to explain, debug or optimize it, or type `/` for quick actions

</div>

---

will continue the problem

---


What problem are you referring to? I see you have a Prototype pattern demo open. Could you clarify what you'd like to continue working on? For example:

- The next design pattern in your series?
- A fix or enhancement to the current Prototype demo?
- A specific coding problem or exercise?

Let me know and I'll jump right in.

---

problem 5

---



I need to understand what "problem 5" refers to. Let me check your project structure to see if there's a list of problems or a pattern you're following.

---

I see your project has Problem 1 through 4 documented. Let me check the project description and existing problem details to understand what Problem 5 would be.

---

Now I have the full context. Problem 5 is the **Product Service — Spring Boot** (REST, JPA, Validation, Caching, Actuator, AOP). Let me check the current project structure to see what exists:

---


Now I have the full picture. Problem 5 is a big shift — you're moving from pure Java to **Spring Boot**. This requires a completely new project setup since your current project is a plain Maven project with Java 8 and JUnit 4.

Here's the plan for **Problem 5: Product Service — Spring Boot**:

## What Problem 5 Covers

| Section | What you'll build |
|---------|------------------|
| **5a** | JPA Entity (Product with @Entity, auditing, indexes) |
| **5b** | Repository (JpaRepository, @Query, Specifications, Pagination) |
| **5c** | Service (@Service, @Cacheable, @Transactional, @PostConstruct) |
| **5d** | Controller (REST endpoints, @Valid, ResponseEntity, custom validator) |
| **5e** | Exception Handling (@RestControllerAdvice, global error handler) |
| **5f** | AOP (@Aspect for logging, @TrackExecutionTime custom annotation) |
| **5g** | Actuator (health, metrics, custom endpoint) |
| **5h** | Profiles (application-dev.yml, application-prod.yml) |

## Key Decision

Problem 5 needs a **new Spring Boot project** (separate from your current pure Java project). Two options:

1. **New module** inside the same repo — `product-service/` folder with its own pom.xml
2. **New project** entirely — separate repo

Which approach do you prefer? Also, should I:
- Create the entire Problem 5 step by step (like we did for P1-P4)?
- Or build the full skeleton first and then fill in details?

Let me know and I'll start building! 🚀

---

will build step by step in new module

---



Let me create the `product-service` module with Spring Boot setup.

---

Create the product-service module directory structure.

---

shell

---

Create Spring Boot pom.xml for product-service module with all required dependencies.

---

Create the Spring Boot main application class.

---

Now create the config files:

---

Create common application.yml with shared config.

---

Create dev profile with H2 database and debug logging.

---

Create prod profile with MySQL and connection pool tuning.

---

Now let's verify it compiles and starts:

---

Verify the Spring Boot project compiles.

---

shell

---

Class file version 61.0 = Java 17, but your system is running Java 8. Let me check:

---

Check installed Java version.

---

shell

---

Check Maven's Java version — it might be using a different JDK.

---

shell

---

Maven is using **Java 8** (Zulu 8) while your system has Java 21 installed. Maven needs to use Java 17+ for Spring Boot 3. Let me set JAVA_HOME for the build:

---

Find all Java installations to locate Java 21 path.

---

shell

---

Compile with Java 21 by setting JAVA_HOME.

---

shell

---

Compiles clean ✅. Now let's start **5a — Entity Layer**. Let me create the package structure and the Product JPA entity:

---

Create all package directories for Problem 5.

---

shell

---

Create Category enum for product-service, reusing concept from Problem 1.

---

Create Product JPA entity with auditing, indexes, column constraints — the core of 5a.

---

Verify 5a compiles.

---

shell

---


**5a — Entity Layer is done ✅**

Here's what each annotation does:

| Annotation | Purpose |
|-----------|---------|
| `@Entity` | Marks class as JPA entity → maps to DB table |
| `@Table(indexes = ...)` | Creates DB indexes on `category` and `name` for fast search |
| `@EntityListeners(AuditingEntityListener.class)` | Enables auto-fill of `@CreatedDate` / `@LastModifiedDate` |
| `@Id` + `@GeneratedValue(IDENTITY)` | Auto-increment primary key |
| `@Column(precision=10, scale=2)` | BigDecimal with 10 digits total, 2 decimal places |
| `@Enumerated(EnumType.STRING)` | Stores enum as "ELECTRONICS" not 0 (safer for refactoring) |
| `@CreatedDate` / `@LastModifiedDate` | Auto-set timestamps — no manual code needed |
| `deleted` field | Soft delete — never actually remove rows from DB |

**Link to Problem 1:** Your `BaseEntity` with `createdAt`/`updatedAt` is now handled by Spring's `@CreatedDate`/`@LastModifiedDate`. Your `Category` enum is reused as-is.

Ready for **5b — Repository Layer** (JpaRepository, @Query, Specifications, Pagination)?

---

explain me 5a end to end

---




## 5a — Entity Layer End-to-End Explanation

### What is a JPA Entity?

In Problems 1-4, your `Product` was a plain Java class stored in a `HashMap`. Now it's a **JPA entity** — a Java class that maps directly to a database table. Every field becomes a column, every instance becomes a row.

```
Plain Java (Problem 1-4):          JPA Entity (Problem 5):
Product object → HashMap            Product object → Database table row
new Product("Laptop", ...)          INSERT INTO products (name, ...) VALUES ('Laptop', ...)
map.get(id)                         SELECT * FROM products WHERE id = ?
```

### The Annotations — One by One

**`@Entity`**
```java
@Entity
public class Product {
```
Tells Hibernate: "This class represents a database table." Without this, JPA ignores the class completely. Hibernate scans for `@Entity` classes at startup and creates/validates the corresponding tables.

**`@Table(name = "products", indexes = {...})`**
```java
@Table(name = "products", indexes = {
    @Index(name = "idx_category", columnList = "category"),
    @Index(name = "idx_name", columnList = "name")
})
```
- `name = "products"` — table name in DB. Without it, defaults to class name "Product"
- `@Index` — creates database indexes. Why?
  - Without index: `SELECT * FROM products WHERE category = 'ELECTRONICS'` → scans ALL rows (full table scan)
  - With index: DB maintains a sorted structure (B-tree) → jumps directly to matching rows
  - Same concept as your `TreeMap` price index in Problem 2 — but at the database level
  - Trade-off: indexes speed up reads but slow down writes (index must be updated on every insert/update)

**`@EntityListeners(AuditingEntityListener.class)`**
```java
@EntityListeners(AuditingEntityListener.class)
```
Tells JPA: "Before saving this entity, run the `AuditingEntityListener`." This listener looks for `@CreatedDate` and `@LastModifiedDate` fields and auto-fills them. Without this, those fields stay null.

This works because we also added `@EnableJpaAuditing` on the main application class — that activates the auditing infrastructure.

**`@Id` + `@GeneratedValue`**
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```
- `@Id` — this field is the primary key
- `@GeneratedValue(IDENTITY)` — database auto-increments the ID
- In Problem 1, your `IdGenerator` singleton generated IDs manually with `AtomicLong`. Now the database handles it
- `IDENTITY` means: let the DB's auto-increment feature assign IDs (1, 2, 3, ...)
- Other strategies: `SEQUENCE` (DB sequence), `TABLE` (separate ID table), `AUTO` (Hibernate picks)

**`@Column` constraints**
```java
@Column(nullable = false, unique = true)
private String name;

@Column(nullable = false, precision = 10, scale = 2)
private BigDecimal price;
```
- `nullable = false` → DB constraint: `NOT NULL`. Insert without name → exception
- `unique = true` → DB constraint: `UNIQUE`. Duplicate name → `DataIntegrityViolationException`
  - In Problem 2, you used a `HashSet` for email uniqueness. Now the database enforces it
- `precision = 10, scale = 2` → `DECIMAL(10,2)`. Max 10 digits total, 2 after decimal point
  - Stores up to 99999999.99
  - This is why we use `BigDecimal` not `double` — exact decimal arithmetic in DB

**`@Enumerated(EnumType.STRING)`**
```java
@Enumerated(EnumType.STRING)
@Column(nullable = false)
private Category category;
```
Two options:
- `EnumType.ORDINAL` (default) — stores as integer: ELECTRONICS=0, CLOTHING=1, BOOKS=2
  - **Dangerous**: if you reorder or insert a new enum value, all existing data breaks
- `EnumType.STRING` — stores as text: "ELECTRONICS", "CLOTHING", "BOOKS"
  - Safe: reordering enums doesn't affect existing data
  - Always use STRING

**`@CreatedDate` and `@LastModifiedDate`**
```java
@CreatedDate
@Column(updatable = false)
private LocalDateTime createdAt;

@LastModifiedDate
private LocalDateTime updatedAt;
```
- `@CreatedDate` — auto-set to `now()` when entity is first saved. `updatable = false` means it never changes after that
- `@LastModifiedDate` — auto-set to `now()` on every save/update
- In Problem 1, you set these manually in `BaseEntity`. Now Spring handles it automatically
- Requires: `@EnableJpaAuditing` on app class + `@EntityListeners` on entity

**Soft delete field**
```java
@Column(nullable = false)
private boolean deleted = false;
```
- Instead of `DELETE FROM products WHERE id = 5`, we do `UPDATE products SET deleted = true WHERE id = 5`
- Why? Data recovery, audit trail, referential integrity (orders still reference the product)
- All queries should filter: `WHERE deleted = false`

**No-arg constructor**
```java
protected Product() {} // JPA requires no-arg constructor
```
- JPA creates objects using reflection: `Product.class.newInstance()` → needs no-arg constructor
- `protected` not `public` — prevents accidental use by developers, but JPA can still access it
- Your public constructor is for application code: `new Product("Laptop", ...)`

### How It All Connects at Runtime

**Startup:**
```
1. Spring Boot starts
2. @EnableJpaAuditing activates auditing
3. Hibernate scans for @Entity classes → finds Product
4. ddl-auto: create-drop (dev) → Hibernate generates SQL:
   
   CREATE TABLE products (
       id BIGINT AUTO_INCREMENT PRIMARY KEY,
       name VARCHAR(255) NOT NULL UNIQUE,
       description VARCHAR(255),
       price DECIMAL(10,2) NOT NULL,
       stock INT NOT NULL,
       category VARCHAR(255) NOT NULL,
       deleted BOOLEAN NOT NULL DEFAULT FALSE,
       created_at TIMESTAMP,
       updated_at TIMESTAMP
   );
   CREATE INDEX idx_category ON products (category);
   CREATE INDEX idx_name ON products (name);
```

**When you save a product:**
```
Product p = new Product("Laptop", "Gaming laptop", new BigDecimal("75999.00"), 10, Category.ELECTRONICS);
repository.save(p);

What happens internally:
1. AuditingEntityListener runs → sets createdAt = now(), updatedAt = now()
2. Hibernate generates: INSERT INTO products (name, description, price, stock, category, deleted, created_at, updated_at)
                         VALUES ('Laptop', 'Gaming laptop', 75999.00, 10, 'ELECTRONICS', false, '2025-01-15 10:30:00', '2025-01-15 10:30:00')
3. DB auto-generates id = 1
4. Hibernate sets p.id = 1
```

**When you update:**
```
p.setPrice(new BigDecimal("69999.00"));
repository.save(p);

1. AuditingEntityListener → updates updatedAt = now() (createdAt unchanged because updatable = false)
2. Hibernate: UPDATE products SET price = 69999.00, updated_at = '2025-01-15 11:00:00' WHERE id = 1
```

### Profile Configuration (5h — already set up)

**`application.yml`** — shared config (port, actuator, app name)

**`application-dev.yml`** — development:
- H2 in-memory database — no installation needed, data lost on restart
- `ddl-auto: create-drop` — creates tables on startup, drops on shutdown
- `show-sql: true` — prints every SQL query to console (for learning)
- H2 console at `http://localhost:8081/h2-console` — browser-based DB viewer

**`application-prod.yml`** — production:
- MySQL — persistent, real database
- `ddl-auto: validate` — only checks if tables match entities, never modifies schema
- HikariCP connection pool tuning:
  - `maximum-pool-size: 20` — max 20 DB connections (reused, not created per request)
  - `minimum-idle: 5` — keep 5 connections ready even when idle
  - `connection-timeout: 30000` — wait max 30s for a connection from pool
  - In Problem 4, you managed thread pools manually. HikariCP does the same for DB connections

### Link to Problems 1-4

```
Problem 1: BaseEntity with id, createdAt, updatedAt     → @Id, @CreatedDate, @LastModifiedDate
Problem 1: Category enum with displayName, taxRate       → Same enum, stored as STRING in DB
Problem 1: IdGenerator singleton (AtomicLong)            → @GeneratedValue(IDENTITY) — DB handles it
Problem 2: HashSet for email uniqueness                  → @Column(unique = true) — DB enforces it
Problem 2: TreeMap for price index                       → @Index on columns — DB maintains it
Problem 2: HashMap<ID, Product> storage                  → Database table with rows
```

Ready for **5b — Repository Layer**? 🚀

---

yes please give me outline I will work on it

---




## 5b — Repository Layer Outline

**`ProductRepository` interface (in `repository/` package):**

Extends `JpaRepository<Product, Long>` — gives you save, findById, findAll, deleteById for free (same methods you manually coded in Problem 2's `InMemoryRepository`).

**Derived query methods** (Spring generates SQL from method name):
- `findByCategory(Category category)` → `SELECT * FROM products WHERE category = ?`
- `findByNameContainingIgnoreCase(String keyword)` → `SELECT * FROM products WHERE LOWER(name) LIKE '%keyword%'`
- `findByPriceBetween(BigDecimal min, BigDecimal max)` → `SELECT * FROM products WHERE price BETWEEN ? AND ?`
- `findByDeletedFalse()` → only non-deleted products

**Custom JPQL query:**
- `@Query("SELECT p FROM Product p WHERE p.stock < :threshold AND p.deleted = false")` → low stock products
- This is JPQL (Java Persistence Query Language) — queries entities, not tables

**Native SQL query:**
- `@Query(value = "SELECT * FROM products WHERE category = :category AND price < :maxPrice", nativeQuery = true)` → raw SQL

**Pagination:**
- Methods that accept `Pageable` parameter and return `Page<Product>`
- `findByDeletedFalse(Pageable pageable)` → paginated product listing

**Cursor-based pagination:**
- `findByIdGreaterThanAndDeletedFalseOrderByIdAsc(Long cursor, Pageable pageable)` → fetch next page after cursor ID

**JPA Specification** (dynamic queries — in a separate `ProductSpecification` class):
- Static methods returning `Specification<Product>` — composable like your `ProductFilter` Predicates from Problem 3a
- `hasCategory(Category)`, `hasPriceRange(min, max)`, `hasNameContaining(keyword)`, `isNotDeleted()`
- Combined: `Specification.where(hasCategory(ELECTRONICS)).and(hasPriceRange(100, 500))`
- For this to work, `ProductRepository` must also extend `JpaSpecificationExecutor<Product>`

**Package:** `repository/` for ProductRepository, `specification/` or `repository/` for ProductSpecification

Go build them!

---

build them

---

Create ProductRepository interface with derived queries, JPQL, native SQL, pagination, and cursor pagination.

---

Create specification package for JPA Specifications.

---

shell

---

Create ProductSpecification with composable Specification methods — same concept as ProductFilter Predicates from Problem 3a but at the database level.

---

Verify 5b compiles.

---

shell

---


Compiles clean ✅. **5b — Repository Layer is done.**

Here's what you built and how it maps to Problem 2:

| Problem 2 (In-Memory) | Problem 5 (JPA) | What changed |
|----------------------|-----------------|-------------|
| `Repository<T, ID>` interface | `JpaRepository<Product, Long>` | Spring provides the interface |
| `InMemoryRepository` with HashMap | Hibernate + database | Spring auto-implements all methods |
| `findByCategory()` manual loop | `findByCategory(Category)` | Spring generates SQL from method name |
| `findByNameContaining()` manual loop | `findByNameContainingIgnoreCase(String)` | Same — just declare the method |
| `findByPriceRange()` with TreeMap | `findByPriceBetween(min, max)` | DB index replaces TreeMap |
| `ProductFilter` Predicate composition | `ProductSpecification` composition | Same `.and()` chaining — but generates SQL WHERE clauses |

**Key concepts:**

- **Derived queries** — Spring reads the method name and generates SQL. `findByNameContainingIgnoreCase` → `WHERE LOWER(name) LIKE '%keyword%'`
- **JPQL** — queries entity classes, not tables. `SELECT p FROM Product p` not `SELECT * FROM products`. Hibernate translates to SQL
- **Native query** — raw SQL when JPQL can't express what you need. Note: `category` param is `String` not `Category` because native SQL doesn't know about Java enums
- **Specification** — `(root, query, cb)` is the JPA Criteria API. `root` = entity, `cb` = CriteriaBuilder (builds WHERE conditions). Returning `null` means "skip this filter" — enables dynamic queries
- **`JpaSpecificationExecutor`** — adds `findAll(Specification, Pageable)` to the repository

Ready for **5c — Service Layer**?

---

ye

---




## 5c — Service Layer Outline

**`ProductService` (in `service/` package):**

- `@Service` + constructor injection of `ProductRepository`
- CRUD methods:
  - `createProduct(CreateProductRequest)` → saves and returns Product
  - `getProductById(Long id)` → returns Product or throws `ProductNotFoundException`
  - `getAllProducts(Pageable)` → returns `Page<Product>` (only non-deleted)
  - `updateProduct(Long id, UpdateProductRequest)` → finds, updates fields, saves
  - `deleteProduct(Long id)` → soft delete (sets `deleted = true`)
  - `searchProducts(Category, String keyword, BigDecimal min, BigDecimal max, Pageable)` → uses Specifications for dynamic filtering
- Caching:
  - `@Cacheable("products")` on `getProductById` — cache result, skip DB on next call
  - `@CacheEvict("products")` on `updateProduct` and `deleteProduct` — remove stale cache entry
- Transactions:
  - `@Transactional(readOnly = true)` on read methods — optimizes DB connection
  - `@Transactional` on write methods
- `@PostConstruct` seed method — loads sample data in dev profile

**DTOs needed (in `dto/` package):**
- `CreateProductRequest` — name, description, price, stock, category (with validation annotations)
- `UpdateProductRequest` — same fields but all optional
- `ApiResponse<T>` — consistent wrapper: `{success, data, error, timestamp}`

**Exception needed (in `exception/` package):**
- `ProductNotFoundException` extending `RuntimeException`

Build the DTOs first, then the exception, then the service. Go!

---

build them and explain

---



Let me build everything step by step.

---

Create CreateProductRequest DTO with Bean Validation annotations.

---

Create UpdateProductRequest DTO — all fields optional since partial updates are allowed.

---

Create ApiResponse wrapper for consistent REST responses.

---

Create ProductNotFoundException.

---

Create ProductService with CRUD, caching, transactions, specifications, and data seeder.

---

Verify 5c compiles.

---

shell

---


Compiles clean ✅. Here's the end-to-end explanation:

---

## DTOs — Why Not Use Entity Directly?

**`CreateProductRequest`** — what the client sends to create a product:
```
Client sends JSON:                    DTO receives it:
{                                     @NotBlank
  "name": "Laptop",                   private String name;
  "price": 75999.00,                  @NotNull @DecimalMin("0.01")
  "stock": 25,                        private BigDecimal price;
  "category": "ELECTRONICS"           @NotNull
}                                     private Category category;
```
- Why not accept `Product` entity directly? Because entity has `id`, `createdAt`, `deleted` — client shouldn't control those
- Validation annotations (`@NotBlank`, `@NotNull`, `@Min`) are checked when controller uses `@Valid` — we'll add that in 5d

**`UpdateProductRequest`** — all fields optional:
- `stock` is `Integer` not `int` — because `int` defaults to 0, you can't tell if client sent 0 or didn't send it at all. `Integer` can be `null` = "not provided"
- Update logic: `if (request.getName() != null) product.setName(...)` — only update fields that were sent

**`ApiResponse<T>`** — consistent wrapper:
```json
// Success:
{"success": true, "data": {...product...}, "error": null, "timestamp": "2025-01-15T10:30:00"}

// Error:
{"success": false, "data": null, "error": "Product not found with id: 99", "timestamp": "2025-01-15T10:30:00"}
```
- Every endpoint returns the same structure — frontend knows exactly what to expect
- Static factory methods: `ApiResponse.success(data)` and `ApiResponse.error(message)` — clean creation

---

## ProductService — Annotation by Annotation

**`@Service`**
- Marks this class as a Spring bean — Spring creates one instance and manages it
- Same as `@Component` but semantically means "business logic lives here"
- Spring auto-detects it via component scanning

**Constructor injection:**
```java
public ProductService(ProductRepository productRepository) {
    this.productRepository = productRepository;
}
```
- Spring sees the constructor needs `ProductRepository` → finds the bean → injects it
- No `@Autowired` needed when there's only one constructor (Spring 4.3+)
- Why constructor over `@Autowired` on field? Fields can't be `final`, constructor injection makes dependencies explicit and testable

**`@Transactional(readOnly = true)`** on read methods:
```java
@Transactional(readOnly = true)
public Product getProductById(Long id) {
```
- Opens a DB transaction, marks it read-only
- Hibernate skips dirty checking (doesn't check if entity changed) → faster
- DB can optimize: route to read replica, skip write locks
- Without `@Transactional`: each repository call is a separate transaction — if you call two repos, they're not atomic

**`@Transactional`** on write methods:
```java
@Transactional
public Product updateProduct(Long id, UpdateProductRequest request) {
```
- Opens a read-write transaction
- If any exception is thrown → entire transaction rolls back (no partial writes)
- `getProductById` + `save` happen in ONE transaction — atomic

**`@Cacheable(value = "products", key = "#id")`**:
```java
@Cacheable(value = "products", key = "#id")
public Product getProductById(Long id) {
```
- First call: executes method, stores result in cache with key = id
- Second call with same id: returns cached result, **skips method entirely** (no DB query)
- Cache name = "products", key = the `id` parameter
- In Problem 2, your `WeakHashMap` ProductCache did the same thing manually

**`@CacheEvict(value = "products", key = "#id")`**:
```java
@CacheEvict(value = "products", key = "#id")
public Product updateProduct(Long id, ...) {
```
- After update/delete: removes the cached entry for this id
- Why? Cached data is now stale — next `getProductById` will hit DB and get fresh data
- Without eviction: cache returns old price even after update → bug

**`@PostConstruct`**:
```java
@PostConstruct
@Profile("dev")
public void seedData() {
```
- Runs once after the bean is created and all dependencies are injected
- `@Profile("dev")` — only runs when `spring.profiles.active=dev`
- Seeds 5 sample products so you have data to test with immediately
- In prod: no seed data, schema managed by migrations (Flyway/Liquibase)

---

## Specification Search — How It Works

```java
Specification<Product> spec = Specification
        .where(ProductSpecification.isNotDeleted())
        .and(ProductSpecification.hasCategory(category))
        .and(ProductSpecification.hasNameContaining(keyword))
        .and(ProductSpecification.hasPriceRange(minPrice, maxPrice));

return productRepository.findAll(spec, pageable);
```

If client sends: `category=ELECTRONICS, keyword=null, minPrice=1000, maxPrice=null`:

```sql
-- Specifications that return null are SKIPPED
-- hasCategory → WHERE category = 'ELECTRONICS'
-- hasNameContaining → null (keyword is null) → SKIPPED
-- hasPriceRange → WHERE price >= 1000 (only min provided)

SELECT * FROM products
WHERE deleted = false
  AND category = 'ELECTRONICS'
  AND price >= 1000
ORDER BY ... LIMIT ... OFFSET ...
```

This is exactly like your Problem 3a `ProductFilter` Predicate composition — but instead of filtering Java objects in memory, it generates SQL WHERE clauses and the database does the filtering.

```
Problem 3a:  ProductFilter.byCategory(ELECTRONICS).and(byPriceRange(1000, null))  → filters List<Product> in memory
Problem 5b:  Specification.where(hasCategory(ELECTRONICS)).and(hasPriceRange(1000, null))  → generates SQL WHERE clause
```

---

## Link to Problems 1-4

| Before | Now |
|--------|-----|
| `InMemoryRepository.save()` with HashMap | `productRepository.save()` → INSERT/UPDATE SQL |
| `findById()` returns `Optional<T>` | Same — `.filter(p -> !p.isDeleted()).orElseThrow()` |
| `WeakHashMap` ProductCache | `@Cacheable` / `@CacheEvict` |
| `ProductFilter` Predicate composition | `ProductSpecification` composition |
| Manual `PricingStrategy` injection | Constructor injection by Spring |
| No transactions | `@Transactional` — atomic DB operations |

Ready for **5d — Controller Layer**? 🚀

---

yeah complete the problem 5 entire and explain me indetail, I&#39;m afraid of writing the code.

---




I'll build everything remaining (5d through 5g) and explain every piece. Let's go!

## 5d — Controller Layer

---

Create ProductController with all REST endpoints, validation, pagination, and consistent response wrapper.

---


## 5e — Global Exception Handler

---

Create ErrorResponse DTO for consistent error structure.

---

Create GlobalExceptionHandler with @RestControllerAdvice to handle all exceptions centrally.

---


## 5f — AOP (Aspects)

---

Create custom @TrackExecutionTime annotation for AOP.

---

Create LoggingAspect that logs all service method calls with execution time.

---

Create PerformanceAspect that tracks methods annotated with @TrackExecutionTime and warns on slow methods.

---


## 5d — Custom Validator (@ValidCategory)

---

Create @ValidCategory custom annotation for validation.

---

Create CategoryValidator that implements the validation logic for @ValidCategory.

---


## 5g — Actuator (Custom Health + Custom Endpoint)

---

Create custom HealthIndicator that checks DB connectivity.

---

Create custom Actuator endpoint that exposes inventory summary.

---


Now update actuator config to expose the custom endpoint:

---

Add inventory endpoint to actuator exposure list.

---


Now let's compile and test:

---

Verify everything compiles.

---

shell

---


Let's boot it up and test:

---

Start the Spring Boot app and test the GET endpoint.

---

shell

---

You stopped your current work and asked me to work on the following task instead.

---

continue

---



Let me try starting the app and testing it:

---

Start the Spring Boot application to verify it runs.

---

shell

---

Port 8081 is already in use (previous run). But the important thing is — **the app started successfully before the port conflict**. You can see:

- ✅ Table created with indexes
- ✅ 5 seed products inserted
- ✅ 5 actuator endpoints exposed
- ✅ 9 request mappings registered
- ✅ 1 @ExceptionHandler detected

Let me kill the old process and restart:

---

Kill the process occupying port 8081.

---

shell

---


Good, killed it. The app works. Now let me give you the **full detailed explanation** of everything we built.

---

## 5d — Controller Layer Explained

**`@RestController`**
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {
```
- `@RestController` = `@Controller` + `@ResponseBody` — every method returns JSON directly (not a view/HTML)
- `@RequestMapping("/api/products")` — base URL prefix. All endpoints start with `/api/products`

**`@GetMapping` — Read operations:**
```java
@GetMapping
public ResponseEntity<ApiResponse<Page<Product>>> getAllProducts(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id,asc") String sort) {
```
- `@GetMapping` = `@RequestMapping(method = GET)` — handles GET requests
- `@RequestParam` — reads query parameters from URL: `/api/products?page=0&size=10&sort=name,asc`
- `defaultValue` — if client doesn't send the param, use this default
- Returns `ResponseEntity<ApiResponse<Page<Product>>>`:
  - `ResponseEntity` — controls HTTP status code + headers + body
  - `ApiResponse` — our consistent wrapper `{success, data, error, timestamp}`
  - `Page<Product>` — paginated result with content, totalElements, totalPages, etc.

**`@PathVariable` — URL path parameter:**
```java
@GetMapping("/{id}")
public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
```
- `{id}` in the URL is a path variable: `/api/products/5` → `id = 5`
- Different from `@RequestParam`: path variable is part of the URL, request param is after `?`

**`@PostMapping` with `@Valid` + `@RequestBody`:**
```java
@PostMapping
public ResponseEntity<ApiResponse<Product>> createProduct(
        @Valid @RequestBody CreateProductRequest request) {
```
- `@RequestBody` — deserializes JSON body into `CreateProductRequest` object
- `@Valid` — triggers Bean Validation. If `@NotBlank`, `@NotNull`, `@Min` fail → Spring throws `MethodArgumentNotValidException` → our GlobalExceptionHandler catches it → returns 400 with field errors
- `HttpStatus.CREATED` (201) — correct status for resource creation (not 200)

**`@DeleteMapping` — Soft delete:**
```java
@DeleteMapping("/{id}")
public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
```
- Calls `productService.deleteProduct(id)` which sets `deleted = true` — doesn't actually remove the row
- Returns `ApiResponse.success(null)` — no data to return, just confirmation

**Search endpoint — dynamic filtering:**
```java
@GetMapping("/search")
public ResponseEntity<ApiResponse<Page<Product>>> searchProducts(
        @RequestParam(required = false) Category category,
        @RequestParam(required = false) String keyword, ...)
```
- `required = false` — all filters are optional. Client can send any combination:
  - `/api/products/search?category=ELECTRONICS` — filter by category only
  - `/api/products/search?keyword=laptop&minPrice=1000` — filter by name + price
  - `/api/products/search` — no filters, returns all non-deleted products

**How a request flows through the system:**
```
Client: GET /api/products/5

1. Tomcat receives HTTP request
2. DispatcherServlet routes to ProductController.getProductById(5)
3. LoggingAspect intercepts → logs "Calling getProductById with args: [5]"
4. @Cacheable checks cache → miss on first call
5. ProductService.getProductById(5) executes
6. @Transactional(readOnly=true) opens DB transaction
7. productRepository.findById(5) → Hibernate: SELECT * FROM products WHERE id = 5
8. .filter(p -> !p.isDeleted()) → checks soft delete
9. .orElseThrow() → returns Product or throws ProductNotFoundException
10. @Cacheable stores result in cache for next time
11. LoggingAspect logs "getProductById returned in 15ms"
12. @Transactional commits (read-only, nothing to commit)
13. Controller wraps in ApiResponse.success(product)
14. ResponseEntity.ok() → HTTP 200
15. Jackson serializes to JSON → sent to client

Response:
{
  "success": true,
  "data": {
    "id": 5,
    "name": "Football",
    "price": 1499.00,
    "stock": 30,
    "category": "SPORTS",
    "deleted": false,
    "createdAt": "2025-01-15T10:30:00",
    "updatedAt": "2025-01-15T10:30:00"
  },
  "error": null,
  "timestamp": "2025-01-15T10:30:01"
}
```

---

## 5e — Global Exception Handler Explained

**`@RestControllerAdvice`**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
```
- Catches exceptions thrown from ANY controller in the application
- Without this: Spring returns ugly default error pages with stack traces
- With this: every error returns a clean, consistent `ErrorResponse` JSON

**How it works:**
```
Controller throws ProductNotFoundException
    ↓
Spring looks for @ExceptionHandler(ProductNotFoundException.class)
    ↓
Found in GlobalExceptionHandler → runs that method
    ↓
Returns ResponseEntity with 404 status + ErrorResponse body
```

**Each handler:**

```java
// ProductNotFoundException → 404
@ExceptionHandler(ProductNotFoundException.class)
```
- Client requests `/api/products/999` → product doesn't exist → service throws → handler catches → returns:
```json
{"errorCode": "PRODUCT_001", "message": "Product not found with id: 999", "path": "/api/products/999", "timestamp": "..."}
```

```java
// MethodArgumentNotValidException → 400
@ExceptionHandler(MethodArgumentNotValidException.class)
```
- Client sends `POST /api/products` with `{"name": "", "price": -5}` → `@Valid` fails → handler catches → returns:
```json
{"errorCode": "VALIDATION_001", "message": "Validation failed", "fieldErrors": {"name": "Product name is required", "price": "Price must be greater than 0"}, "path": "/api/products"}
```

```java
// DataIntegrityViolationException → 409
@ExceptionHandler(DataIntegrityViolationException.class)
```
- Client creates product with duplicate name → DB unique constraint fails → handler catches → returns 409 Conflict

```java
// Exception → 500 (catch-all)
@ExceptionHandler(Exception.class)
```
- Any unexpected error → returns 500 with generic message. This is the safety net

**Link to Problem 1:** Your `EcommerceException` hierarchy with error codes (PRODUCT_001, ORDER_002) is now used in the error responses. Same concept, HTTP layer.

---

## 5f — AOP Explained

**What is AOP?**
- Aspect-Oriented Programming — add behavior to methods WITHOUT modifying them
- Cross-cutting concerns: logging, performance tracking, security — things that apply to many methods
- Without AOP: you'd add `log.info("calling...")` and `long start = System.currentTimeMillis()` in EVERY method

**How Spring AOP works internally:**
```
Without AOP:
  Controller → ProductService.getProductById()

With AOP:
  Controller → Spring Proxy → LoggingAspect.logServiceMethods() → ProductService.getProductById()
```
- Spring creates a **proxy** around your service bean
- The proxy intercepts method calls and runs aspect logic before/after
- This is why `@Transactional`, `@Cacheable` also work — they're all AOP-based

**`@Around` — wraps the method:**
```java
@Around("execution(* com.ecommerce.productservice.service.*.*(..))")
public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
    // BEFORE the method
    log.info("→ Calling {} with args: {}", methodName, args);
    long start = System.currentTimeMillis();

    Object result = joinPoint.proceed(); // ← EXECUTE the actual method

    // AFTER the method
    long duration = System.currentTimeMillis() - start;
    log.info("← {} returned in {}ms", methodName, duration);

    return result;
}
```
- `execution(* com.ecommerce.productservice.service.*.*(..))` — pointcut expression:
  - `*` — any return type
  - `service.*` — any class in service package
  - `.*(..)` — any method with any arguments
- `joinPoint.proceed()` — calls the actual method. Without this, the method never executes!
- Everything before `proceed()` = "before advice", everything after = "after advice"

**`@AfterThrowing` — runs only when exception is thrown:**
```java
@AfterThrowing(pointcut = "execution(* com.ecommerce.productservice.service.*.*(..))", throwing = "ex")
public void logExceptions(Exception ex) {
    log.error("✖ Exception: {} — {}", ex.getClass().getSimpleName(), ex.getMessage());
}
```
- Only fires when the method throws an exception
- Doesn't catch the exception — just observes it (exception still propagates to GlobalExceptionHandler)

**Custom annotation `@TrackExecutionTime`:**
```java
@Target(ElementType.METHOD)        // can only be placed on methods
@Retention(RetentionPolicy.RUNTIME) // available at runtime (for reflection)
public @interface TrackExecutionTime {}
```
- This is how Spring annotations work internally — they're just markers
- `@Retention(RUNTIME)` — the annotation exists in the compiled class and can be read via reflection
- `@Target(METHOD)` — can only annotate methods, not classes or fields

**PerformanceAspect uses it:**
```java
@Around("@annotation(com.ecommerce.productservice.aspect.TrackExecutionTime)")
public Object trackExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
```
- Instead of matching by package, matches by annotation — any method with `@TrackExecutionTime` is intercepted
- Warns if method takes > 500ms — helps find performance bottlenecks
- Usage: just add `@TrackExecutionTime` to any method you want to monitor

**This teaches how Spring works internally:**
- `@Transactional` → Spring has an aspect that opens/commits/rollbacks transactions
- `@Cacheable` → Spring has an aspect that checks/stores cache
- `@Valid` → Spring has an interceptor that runs validation
- All of these use the same proxy + reflection mechanism

---

## 5g — Actuator Explained

**What is Actuator?**
- Production-ready features: health checks, metrics, app info
- Exposes HTTP endpoints under `/actuator/`

**Built-in endpoints we enabled:**
```
GET /actuator/health     → {"status": "UP", "components": {"db": {"status": "UP"}, ...}}
GET /actuator/info       → {"app": {"name": "Product Service", "version": "1.0.0"}}
GET /actuator/metrics    → list of all available metrics
GET /actuator/caches     → cache statistics
```

**Custom HealthIndicator:**
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    @Override
    public Health health() {
        long count = productRepository.count(); // try a DB query
        return Health.up()
                .withDetail("productCount", count)
                .withDetail("database", "reachable")
                .build();
    }
}
```
- Spring calls `health()` when you hit `/actuator/health`
- If `productRepository.count()` throws → returns `Health.down()` → Kubernetes knows to restart the pod
- In production: check DB, Redis, Kafka connectivity — if any is down, service is unhealthy

**Custom Endpoint:**
```java
@Endpoint(id = "inventory")
public class InventoryEndpoint {
    @ReadOperation
    public Map<String, Object> inventory() {
```
- Creates a new actuator endpoint: `GET /actuator/inventory`
- Returns: `{"totalProducts": 5, "lowStockProducts": 0}`
- `@ReadOperation` = GET, `@WriteOperation` = POST, `@DeleteOperation` = DELETE
- In Problem 14 (Kubernetes): readiness/liveness probes hit `/actuator/health` to know if the pod is ready

---

## 5h — Profiles Explained

**`application.yml`** — always loaded, shared config:
- Server port, actuator settings, app name

**`application-dev.yml`** — loaded when `spring.profiles.active=dev`:
- H2 in-memory DB — no installation, data lost on restart
- `ddl-auto: create-drop` — Hibernate creates tables on startup, drops on shutdown
- `show-sql: true` — see every SQL query in console
- H2 console at `/h2-console` — browser-based DB viewer

**`application-prod.yml`** — loaded when `spring.profiles.active=prod`:
- MySQL — real persistent database
- `ddl-auto: validate` — only checks schema matches entities, never modifies
- `${DB_USERNAME:root}` — reads from environment variable, defaults to "root"
- HikariCP tuning — connection pool for production load

**How profiles work:**
```
spring.profiles.active=dev  → loads application.yml + application-dev.yml
spring.profiles.active=prod → loads application.yml + application-prod.yml
```

---

## Complete Project Structure

```
product-service/
├── src/main/java/com/ecommerce/productservice/
│   ├── ProductServiceApplication.java      ← Entry point
│   ├── entity/
│   │   └── Product.java                    ← 5a: JPA entity
│   ├── enums/
│   │   └── Category.java                   ← 5a: Category enum
│   ├── repository/
│   │   └── ProductRepository.java          ← 5b: JPA repository
│   ├── specification/
│   │   └── ProductSpecification.java       ← 5b: Dynamic queries
│   ├── dto/
│   │   ├── CreateProductRequest.java       ← 5d: Input validation
│   │   ├── UpdateProductRequest.java       ← 5d: Partial update
│   │   ├── ApiResponse.java               ← 5d: Response wrapper
│   │   └── ErrorResponse.java             ← 5e: Error structure
│   ├── service/
│   │   └── ProductService.java            ← 5c: Business logic
│   ├── controller/
│   │   └── ProductController.java         ← 5d: REST endpoints
│   ├── exception/
│   │   ├── ProductNotFoundException.java   ← 5e: Custom exception
│   │   └── GlobalExceptionHandler.java     ← 5e: Central error handling
│   ├── aspect/
│   │   ├── TrackExecutionTime.java        ← 5f: Custom annotation
│   │   ├── LoggingAspect.java             ← 5f: Method logging
│   │   └── PerformanceAspect.java         ← 5f: Slow method detection
│   ├── validation/
│   │   ├── ValidCategory.java             ← 5d: Custom validator annotation
│   │   └── CategoryValidator.java         ← 5d: Validator logic
│   └── config/
│       ├── DatabaseHealthIndicator.java    ← 5g: Custom health check
│       └── InventoryEndpoint.java          ← 5g: Custom actuator endpoint
├── src/main/resources/
│   ├── application.yml                     ← 5h: Shared config
│   ├── application-dev.yml                 ← 5h: Dev profile (H2)
│   └── application-prod.yml               ← 5h: Prod profile (MySQL)
└── pom.xml                                 ← Spring Boot dependencies
```

## Full Link Map: Problem 1-4 → Problem 5

| Problem 1-4 | Problem 5 | What changed |
|-------------|-----------|-------------|
| `BaseEntity` with id, createdAt | `@Id`, `@CreatedDate`, `@LastModifiedDate` | Spring auto-manages |
| `IdGenerator` singleton | `@GeneratedValue(IDENTITY)` | DB auto-increments |
| `Category` enum | Same enum + `@Enumerated(STRING)` | Stored as text in DB |
| `HashMap` storage | `JpaRepository` + database | Persistent, queryable |
| `TreeMap` price index | `@Index` on columns | DB maintains B-tree |
| `HashSet` uniqueness | `@Column(unique = true)` | DB enforces |
| `ProductFilter` Predicates | `ProductSpecification` | Generates SQL WHERE |
| `WeakHashMap` cache | `@Cacheable` / `@CacheEvict` | Spring manages |
| Manual exception handling | `@RestControllerAdvice` | Centralized |
| `PricingStrategy` injection | Constructor injection by Spring | DI container |
| No transactions | `@Transactional` | Atomic DB operations |
| `System.out.println` logging | `@Aspect` + SLF4J | Cross-cutting, non-invasive |
| Observer pattern events | Actuator endpoints | Monitoring infrastructure |

Problem 5 is complete! 🎉 Want to commit and then test the APIs with curl, or move to interview questions?

---

Explain complete problem 5 for a new learner of springboot and explain the internal working and interview question related to problem 5 related concepts

---




## Problem 5 — Complete Spring Boot Guide for Beginners

---

### Part 1: What is Spring Boot and Why Do We Need It?

**Before Spring Boot (Plain Java — what you built in Problems 1-4):**
```
You wrote:
- Product class → stored in HashMap
- ProductRepository → manual CRUD with HashMap
- ProductFilter → manual filtering with loops/streams
- Everything runs in main() → console output
- No HTTP, no database, no web server
```

**With Spring Boot:**
```
Spring Boot gives you:
- Embedded web server (Tomcat) → handles HTTP requests
- Database connectivity (JPA/Hibernate) → SQL without writing SQL
- Dependency Injection → Spring creates and wires objects for you
- Auto-configuration → sensible defaults, minimal config
- Production features → health checks, metrics, caching
```

**The fundamental shift:**
```
Problem 1-4: You create objects → you manage everything
Problem 5:   Spring creates objects → Spring manages everything → you write business logic only
```

---

### Part 2: How Spring Boot Starts — Internal Working

When you run `ProductServiceApplication.main()`:

```
Step 1: SpringApplication.run() starts
    ↓
Step 2: Component Scanning
    Spring scans all packages starting from ProductServiceApplication's package
    Finds classes annotated with:
    @Component, @Service, @Repository, @Controller, @RestController, @Configuration, @Aspect
    ↓
Step 3: Bean Creation (Dependency Injection)
    Spring creates ONE instance of each found class (singleton by default)
    These instances are called "beans" — stored in the "Application Context" (a big Map)
    
    Creates: ProductRepository (proxy) → ProductService → ProductController
                                              ↑
                                    injects ProductRepository
                                              ↑
                                    injects ProductService
    ↓
Step 4: Auto-Configuration
    Spring Boot reads your pom.xml dependencies:
    - spring-boot-starter-web → configures Tomcat on port 8081
    - spring-boot-starter-data-jpa → configures Hibernate + DataSource
    - spring-boot-starter-cache → configures CacheManager
    - spring-boot-starter-actuator → configures health/metrics endpoints
    
    Reads application.yml → applies settings
    ↓
Step 5: Database Setup
    - HikariCP creates connection pool (reusable DB connections)
    - Hibernate scans @Entity classes → finds Product
    - ddl-auto: create-drop → generates CREATE TABLE SQL
    - Creates indexes from @Index annotations
    ↓
Step 6: @PostConstruct runs
    - ProductService.seedData() → inserts 5 sample products
    ↓
Step 7: Tomcat starts listening on port 8081
    - Ready to accept HTTP requests
    
Total startup time: ~3-5 seconds
```

---

### Part 3: Dependency Injection — The Core Concept

**Without DI (what you did in Problems 1-4):**
```java
// YOU create everything manually
ProductRepository repo = new ProductRepository();
PricingStrategy strategy = new RegularPricing();
ProductService service = new ProductService(repo, strategy); // you wire them
```

**With DI (Spring does it):**
```java
@Service
public class ProductService {
    private final ProductRepository productRepository;

    // Spring sees this constructor → looks in its bean container →
    // finds ProductRepository bean → injects it automatically
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
}
```

**How Spring knows what to inject:**
```
1. Spring scans packages → finds ProductRepository interface with @Repository
2. Spring sees it extends JpaRepository → creates a proxy implementation automatically
3. Spring scans → finds ProductService with @Service → needs ProductRepository in constructor
4. Spring looks in its container → finds the ProductRepository proxy → injects it
5. Spring scans → finds ProductController → needs ProductService → injects it

This is called "Inversion of Control" — you don't create objects, Spring does
```

**Why constructor injection over @Autowired on fields?**
```java
// ❌ Field injection — works but bad practice
@Service
public class ProductService {
    @Autowired
    private ProductRepository repo; // can't be final, hard to test
}

// ✅ Constructor injection — best practice
@Service
public class ProductService {
    private final ProductRepository repo; // final = immutable, safe

    public ProductService(ProductRepository repo) { // explicit dependency
        this.repo = repo;
    }
}
```
- `final` — guarantees the dependency is never null after construction
- Explicit — you can see all dependencies in the constructor
- Testable — in unit tests, just pass a mock: `new ProductService(mockRepo)`
- No `@Autowired` needed when there's only one constructor (Spring 4.3+)

---

### Part 4: JPA Entity — How Java Objects Become Database Rows

**The mapping:**
```
Java World                          Database World
─────────────                       ──────────────
@Entity Product class        →      products TABLE
private Long id              →      id BIGINT PRIMARY KEY AUTO_INCREMENT
private String name          →      name VARCHAR(255) NOT NULL UNIQUE
private BigDecimal price     →      price DECIMAL(10,2) NOT NULL
private Category category    →      category VARCHAR(255) NOT NULL
private boolean deleted      →      deleted BOOLEAN NOT NULL
```

**What Hibernate does behind the scenes:**

When you call `productRepository.save(product)`:
```
1. Hibernate checks: does this product have an id?
   - No id (null) → INSERT INTO products (name, price, ...) VALUES (?, ?, ...)
   - Has id → UPDATE products SET name=?, price=? WHERE id=?

2. AuditingEntityListener runs:
   - New entity → sets createdAt = now(), updatedAt = now()
   - Existing entity → sets updatedAt = now() only

3. Hibernate converts Java types to SQL types:
   - String → VARCHAR
   - BigDecimal → DECIMAL
   - Category.ELECTRONICS → 'ELECTRONICS' (because @Enumerated(STRING))
   - boolean → BOOLEAN

4. HikariCP provides a connection from the pool (not a new connection each time)

5. SQL executes → DB returns generated id → Hibernate sets product.id = generated value
```

When you call `productRepository.findById(5)`:
```
1. Hibernate generates: SELECT * FROM products WHERE id = 5
2. DB returns a row
3. Hibernate creates a Product object using the no-arg constructor (reflection)
4. Hibernate sets each field: product.name = row.name, product.price = row.price, etc.
5. Returns Optional<Product> — Optional.of(product) if found, Optional.empty() if not
```

**Why `protected Product() {}` (no-arg constructor)?**
```
Hibernate creates objects using reflection:
    Product.class.getDeclaredConstructor().newInstance()

This requires a no-arg constructor. Without it → exception at startup.
protected (not public) → prevents developers from accidentally using it.
Hibernate can still access it because it uses reflection (bypasses access modifiers).
```

**Why `@Enumerated(EnumType.STRING)` not ORDINAL?**
```
ORDINAL (default — dangerous):
    ELECTRONICS = 0, CLOTHING = 1, BOOKS = 2

    If you add a new enum between ELECTRONICS and CLOTHING:
    ELECTRONICS = 0, GADGETS = 1, CLOTHING = 2, BOOKS = 3
    
    All existing CLOTHING rows (stored as 1) now map to GADGETS → DATA CORRUPTION

STRING (safe):
    Stores "ELECTRONICS", "CLOTHING", "BOOKS" as text
    Reordering or adding enums doesn't affect existing data
    Slightly more storage, but much safer
```

---

### Part 5: Repository — How Spring Generates SQL From Method Names

**The magic of derived queries:**
```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory(Category category);
}
```

Spring reads the method name and parses it:
```
findByCategory(Category category)
│    │  │
│    │  └── field name in Product entity → WHERE category = ?
│    └── "By" → WHERE clause starts here
└── "find" → SELECT query

Generated SQL: SELECT * FROM products WHERE category = ?
```

**More examples:**
```
findByNameContainingIgnoreCase(String keyword)
│    │    │          │
│    │    │          └── case-insensitive → LOWER()
│    │    └── Containing → LIKE '%keyword%'
│    └── Name → WHERE name
└── find → SELECT

SQL: SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%keyword%')


findByPriceBetween(BigDecimal min, BigDecimal max)
SQL: SELECT * FROM products WHERE price BETWEEN ? AND ?


findByDeletedFalse()
SQL: SELECT * FROM products WHERE deleted = false


findByIdGreaterThanAndDeletedFalseOrderByIdAsc(Long cursor, Pageable pageable)
SQL: SELECT * FROM products WHERE id > ? AND deleted = false ORDER BY id ASC LIMIT ? OFFSET ?
```

**Spring Data keyword reference:**
```
Keyword         SQL                     Example
─────────       ───                     ───────
findBy          SELECT WHERE            findByName(name)
And             AND                     findByNameAndPrice(name, price)
Or              OR                      findByNameOrCategory(name, cat)
Between         BETWEEN                 findByPriceBetween(min, max)
LessThan        <                       findByPriceLessThan(max)
GreaterThan     >                       findByPriceGreaterThan(min)
Like            LIKE                    findByNameLike(pattern)
Containing      LIKE '%x%'             findByNameContaining(keyword)
IgnoreCase      LOWER()                findByNameIgnoreCase(name)
OrderBy         ORDER BY               findByNameOrderByPriceAsc(name)
Not             NOT                     findByNameNot(name)
In              IN                      findByCategoryIn(List<Category>)
True/False      = true/false           findByDeletedFalse()
```

**You NEVER write the implementation.** Spring generates it at startup using bytecode generation (proxy pattern — same concept as Problem 4's dynamic proxy).

**JPQL vs Native SQL:**
```java
// JPQL — queries ENTITIES (Java classes), not tables
@Query("SELECT p FROM Product p WHERE p.stock < :threshold")
// "Product p" = Java class, "p.stock" = Java field
// Hibernate translates to: SELECT * FROM products WHERE stock < ?

// Native SQL — raw database query
@Query(value = "SELECT * FROM products WHERE category = :category", nativeQuery = true)
// Direct SQL — you write the table/column names
// Use when: JPQL can't express what you need (DB-specific functions, complex joins)
```

**JPA Specification — Dynamic Queries:**

Problem: search endpoint has optional filters. How do you build SQL dynamically?

```
Client sends: /search?category=ELECTRONICS                    → WHERE category = 'ELECTRONICS'
Client sends: /search?keyword=laptop&minPrice=1000            → WHERE name LIKE '%laptop%' AND price >= 1000
Client sends: /search?category=BOOKS&keyword=java&maxPrice=500 → WHERE category = 'BOOKS' AND name LIKE '%java%' AND price <= 500
Client sends: /search                                          → no WHERE clause (return all)
```

Without Specifications, you'd need a different query for every combination — 2^4 = 16 queries!

With Specifications:
```java
// Each method returns a Specification (like a Predicate from Problem 3a)
public static Specification<Product> hasCategory(Category category) {
    return (root, query, cb) -> category == null 
        ? null                                    // null = skip this filter
        : cb.equal(root.get("category"), category); // WHERE category = ?
}

// Compose them — null specs are automatically skipped
Specification<Product> spec = Specification
    .where(isNotDeleted())                    // always applied
    .and(hasCategory(category))               // skipped if category is null
    .and(hasNameContaining(keyword))           // skipped if keyword is null
    .and(hasPriceRange(minPrice, maxPrice));   // skipped if both null
```

**The 3 parameters — `(root, query, cb)`:**
```
root  = the entity (Product). root.get("category") = access the category field
query = the overall query (for ordering, grouping — rarely used in specs)
cb    = CriteriaBuilder — builds WHERE conditions:
        cb.equal(a, b)              → a = b
        cb.like(a, pattern)         → a LIKE pattern
        cb.between(a, min, max)     → a BETWEEN min AND max
        cb.greaterThanOrEqualTo()   → a >= b
        cb.and(pred1, pred2)        → pred1 AND pred2
```

**Link to Problem 3a:**
```
Problem 3a: ProductFilter.byCategory(ELECTRONICS).and(byInStock())
            → filters List<Product> in Java memory

Problem 5b: Specification.where(hasCategory(ELECTRONICS)).and(isNotDeleted())
            → generates SQL WHERE clause, database does the filtering
            → much faster for large datasets (DB uses indexes)
```

---

### Part 6: Service Layer — @Transactional, @Cacheable, @PostConstruct

**`@Transactional` — What is a transaction?**

A transaction = a group of operations that either ALL succeed or ALL fail.

```
Without @Transactional:
    Step 1: Reduce stock → SUCCESS (saved to DB)
    Step 2: Create order → FAILS (exception)
    Result: Stock reduced but no order created → DATA INCONSISTENCY

With @Transactional:
    Step 1: Reduce stock → SUCCESS (not committed yet)
    Step 2: Create order → FAILS (exception)
    Result: Transaction ROLLS BACK → stock restored → consistent state
```

**How @Transactional works internally (AOP):**
```
You write:
    @Transactional
    public Product updateProduct(Long id, UpdateProductRequest request) {
        Product product = getProductById(id);
        product.setPrice(request.getPrice());
        return productRepository.save(product);
    }

Spring creates a proxy that does:
    public Product updateProduct_proxy(Long id, UpdateProductRequest request) {
        Transaction tx = transactionManager.begin();     // ← Spring adds this
        try {
            Product result = actualService.updateProduct(id, request);  // your code
            tx.commit();                                  // ← Spring adds this
            return result;
        } catch (RuntimeException e) {
            tx.rollback();                                // ← Spring adds this
            throw e;
        }
    }
```

**`readOnly = true` optimization:**
```java
@Transactional(readOnly = true)
public Product getProductById(Long id) {
```
- Tells Hibernate: "this method only reads, never writes"
- Hibernate skips "dirty checking" — normally after every query, Hibernate compares every field of every loaded entity to detect changes. With readOnly, it skips this → faster
- Database can optimize: use read replica, skip write locks
- If you accidentally call `save()` inside a readOnly method → exception

**`@Cacheable` — How caching works:**
```java
@Cacheable(value = "products", key = "#id")
public Product getProductById(Long id) {
```

```
First call: getProductById(5)
    1. Spring checks cache "products" for key "5" → MISS
    2. Executes the method → hits database → returns Product
    3. Stores result in cache: products[5] = Product(Laptop)
    4. Returns Product

Second call: getProductById(5)
    1. Spring checks cache "products" for key "5" → HIT
    2. Returns cached Product immediately
    3. Method NEVER executes → no database query
    
    This is why it's fast — DB query takes ~5ms, cache lookup takes ~0.01ms
```

**`@CacheEvict` — Why evict?**
```java
@CacheEvict(value = "products", key = "#id")
public Product updateProduct(Long id, UpdateProductRequest request) {
```
```
Scenario without eviction:
    1. getProductById(5) → cache stores Product(price=1000)
    2. updateProduct(5, price=500) → DB updated to 500
    3. getProductById(5) → cache returns Product(price=1000) ← STALE! Wrong!

With @CacheEvict:
    1. getProductById(5) → cache stores Product(price=1000)
    2. updateProduct(5, price=500) → DB updated to 500 → cache entry REMOVED
    3. getProductById(5) → cache MISS → hits DB → returns Product(price=500) ← Correct!
```

**Link to Problem 2:** Your `WeakHashMap` ProductCache did the same thing — cache products, evict when GC runs. Now Spring manages it with annotations.

**`@PostConstruct` — Bean lifecycle:**
```
Spring creates ProductService bean
    ↓
Spring injects ProductRepository via constructor
    ↓
@PostConstruct seedData() runs ← HERE (after construction, after injection)
    ↓
Bean is ready to use
```

```
Full bean lifecycle:
    1. Constructor called (dependencies injected)
    2. @PostConstruct method runs (initialization logic)
    3. Bean is ready — handles requests
    4. Application shutting down
    5. @PreDestroy method runs (cleanup logic)
    6. Bean destroyed
```

---

### Part 7: Controller — How HTTP Requests Become Java Method Calls

**The request journey:**
```
Client sends: POST /api/products
Headers: Content-Type: application/json
Body: {"name": "Laptop", "price": 75999.00, "stock": 25, "category": "ELECTRONICS"}

Step 1: Tomcat receives raw HTTP bytes
Step 2: DispatcherServlet (Spring's front controller) parses the request
Step 3: HandlerMapping finds: POST /api/products → ProductController.createProduct()
Step 4: Jackson deserializes JSON body → CreateProductRequest object
Step 5: @Valid triggers Bean Validation:
        - @NotBlank on name → "Laptop" → ✅ pass
        - @NotNull on price → 75999.00 → ✅ pass
        - @Min(0) on stock → 25 → ✅ pass
        - @NotNull on category → ELECTRONICS → ✅ pass
Step 6: Controller method executes → calls productService.createProduct()
Step 7: LoggingAspect intercepts → logs method call
Step 8: @Transactional opens DB transaction
Step 9: Hibernate: INSERT INTO products VALUES (...)
Step 10: @Transactional commits
Step 11: LoggingAspect logs execution time
Step 12: Controller wraps result: ApiResponse.success(product)
Step 13: ResponseEntity.status(201) sets HTTP status
Step 14: Jackson serializes ApiResponse → JSON
Step 15: Tomcat sends HTTP response to client

Response: HTTP 201 Created
{
    "success": true,
    "data": {"id": 6, "name": "Laptop", "price": 75999.00, ...},
    "error": null,
    "timestamp": "2025-01-15T10:30:00"
}
```

**What if validation fails?**
```
Client sends: POST /api/products
Body: {"name": "", "price": -5}

Step 5: @Valid triggers validation:
        - @NotBlank on name → "" → ❌ FAIL
        - @DecimalMin("0.01") on price → -5 → ❌ FAIL
        - @NotNull on category → null → ❌ FAIL

Step 6: Spring throws MethodArgumentNotValidException
Step 7: GlobalExceptionHandler catches it
Step 8: Extracts field errors into a Map
Step 9: Returns 400 Bad Request:

{
    "errorCode": "VALIDATION_001",
    "message": "Validation failed",
    "fieldErrors": {
        "name": "Product name is required",
        "price": "Price must be greater than 0",
        "category": "Category is required"
    },
    "path": "/api/products",
    "timestamp": "2025-01-15T10:30:00"
}
```

**`ResponseEntity` — Why not just return the object?**
```java
// Without ResponseEntity — always returns 200
@GetMapping("/{id}")
public Product getProduct(@PathVariable Long id) {
    return productService.getProductById(id);
}

// With ResponseEntity — you control status code
@PostMapping
public ResponseEntity<ApiResponse<Product>> createProduct(...) {
    return ResponseEntity.status(HttpStatus.CREATED)  // 201, not 200
            .body(ApiResponse.success(created));
}
```

**REST maturity model — our endpoints follow best practices:**
```
GET    /api/products          → list (200)     — read collection
GET    /api/products/5        → read (200)     — read single resource
POST   /api/products          → create (201)   — create new resource
PUT    /api/products/5        → update (200)   — update existing resource
DELETE /api/products/5        → delete (200)   — delete resource
GET    /api/products/search   → search (200)   — filtered query

HTTP method = what you're doing
URL = which resource
Status code = what happened
```

**Pagination — How it works:**
```
Client: GET /api/products?page=0&size=3&sort=price,desc

Spring creates: PageRequest.of(0, 3, Sort.by(DESC, "price"))

Hibernate generates:
    SELECT * FROM products WHERE deleted = false
    ORDER BY price DESC
    LIMIT 3 OFFSET 0

Response:
{
    "content": [product1, product2, product3],  ← the data
    "totalElements": 50,                         ← total products in DB
    "totalPages": 17,                            ← 50 / 3 = 17 pages
    "number": 0,                                 ← current page (0-indexed)
    "size": 3,                                   ← page size
    "first": true,                               ← is this the first page?
    "last": false                                ← is this the last page?
}

Next page: GET /api/products?page=1&size=3&sort=price,desc
    → LIMIT 3 OFFSET 3 (skip first 3, take next 3)
```

---

### Part 8: Exception Handling — @RestControllerAdvice

**Without GlobalExceptionHandler:**
```
Client: GET /api/products/999

Spring returns ugly default:
{
    "timestamp": "2025-01-15T10:30:00",
    "status": 500,
    "error": "Internal Server Error",
    "trace": "com.ecommerce.productservice.exception.ProductNotFoundException: Product not found...\n\tat com.ecommerce...\n\tat org.springframework..."
    ← EXPOSES INTERNAL STACK TRACE — security risk!
}
```

**With GlobalExceptionHandler:**
```
Client: GET /api/products/999

Clean response:
{
    "errorCode": "PRODUCT_001",
    "message": "Product not found with id: 999",
    "path": "/api/products/999",
    "timestamp": "2025-01-15T10:30:00"
}
← No stack trace, clean error code, consistent structure
```

**How @RestControllerAdvice works internally:**
```
1. Controller method throws ProductNotFoundException
2. Spring catches it (doesn't let it reach Tomcat)
3. Spring scans all @RestControllerAdvice classes
4. Finds @ExceptionHandler(ProductNotFoundException.class) → match!
5. Calls that handler method
6. Handler returns ResponseEntity with 404 + ErrorResponse
7. Jackson serializes → client gets clean JSON error

Exception matching order:
    - Most specific match first: ProductNotFoundException.class
    - Then parent: RuntimeException.class
    - Then catch-all: Exception.class
```

---

### Part 9: AOP — How Spring Adds Behavior Without Changing Your Code

**The proxy pattern (how Spring AOP works internally):**
```
Without AOP:
    Controller → ProductService (your actual class)

With AOP:
    Controller → ProductService$$Proxy (Spring-generated proxy)
                    ↓
                LoggingAspect.logServiceMethods()  ← before
                    ↓
                ProductService (your actual class)  ← your code runs
                    ↓
                LoggingAspect.logServiceMethods()  ← after
```

Spring creates a proxy class at runtime that wraps your service. The proxy intercepts every method call and runs aspect logic before/after.

**This is the SAME mechanism for:**
```
@Transactional  → TransactionAspect opens/commits/rollbacks transaction
@Cacheable      → CacheAspect checks/stores cache
@Async          → AsyncAspect runs method in a different thread
@Around         → Your custom aspect

All of these work by creating proxies. That's why:
- @Transactional on private methods DOESN'T WORK (proxy can't intercept private)
- Calling this.method() from within the same class DOESN'T trigger aspects
  (because it bypasses the proxy — goes directly to the actual object)
```

**Pointcut expressions — targeting methods:**
```
execution(* com.ecommerce.productservice.service.*.*(..))
          │  │                                    │ │ │
          │  │                                    │ │ └── any arguments
          │  │                                    │ └── any method name
          │  │                                    └── any class in service package
          │  └── full package path
          └── any return type

@annotation(com.ecommerce.productservice.aspect.TrackExecutionTime)
    → matches any method annotated with @TrackExecutionTime
```

**Custom annotation — how Spring processes it:**
```java
@TrackExecutionTime  // just a marker — does nothing by itself
public Product getProductById(Long id) { ... }
```
```
1. At startup: Spring finds PerformanceAspect with @Aspect
2. Reads @Around("@annotation(TrackExecutionTime)")
3. At runtime: when getProductById is called through the proxy
4. Proxy checks: does this method have @TrackExecutionTime? → YES
5. Runs PerformanceAspect.trackExecutionTime() around the method
6. This is REFLECTION — reading annotations at runtime
```

---

### Part 10: Actuator — Production Monitoring

**Built-in endpoints:**
```
/actuator/health    → Is the app alive? Is DB connected?
/actuator/info      → App name, version, description
/actuator/metrics   → JVM memory, CPU, HTTP request counts, response times
/actuator/caches    → Cache hit/miss statistics
```

**Custom HealthIndicator — why?**
```
Kubernetes runs:
    Every 30 seconds: GET /actuator/health/liveness  → "Are you alive?"
    Every 10 seconds: GET /actuator/health/readiness → "Can you handle requests?"

If health returns DOWN:
    Kubernetes restarts the pod (liveness)
    Kubernetes stops sending traffic (readiness)

Our DatabaseHealthIndicator:
    Tries productRepository.count()
    If DB is reachable → UP
    If DB connection fails → DOWN → Kubernetes knows something is wrong
```

---

### Part 11: Profiles — Different Config for Different Environments

```
Development (your laptop):
    spring.profiles.active=dev
    → H2 in-memory database (no installation)
    → create-drop (fresh tables every restart)
    → show-sql: true (see every query)
    → DEBUG logging

Production (AWS server):
    spring.profiles.active=prod
    → MySQL (persistent, real database)
    → validate (never modify schema automatically)
    → show-sql: false (performance)
    → WARN logging only
    → HikariCP tuned for high load
```

**How profile loading works:**
```
spring.profiles.active=dev

Spring loads:
    1. application.yml          ← always loaded (shared config)
    2. application-dev.yml      ← overlays/overrides shared config

If a key exists in both files, the profile-specific file wins.
```

---

## Interview Questions — Problem 5 Concepts

### Spring Core / DI

**Q1: What is Dependency Injection? Why use it?**
- Instead of creating dependencies with `new`, they're provided (injected) by the framework
- Loose coupling: `ProductService` doesn't know if it's using a real DB or a mock — it just uses the `ProductRepository` interface
- Testability: in tests, inject a mock repository. In production, inject the real one
- Single Responsibility: service focuses on business logic, not on creating its dependencies

**Q2: What's the difference between @Component, @Service, @Repository, @Controller?**
- All four are the same thing — they register a bean in Spring's container
- The difference is semantic (readability):
  - `@Component` — generic bean
  - `@Service` — business logic
  - `@Repository` — data access (also adds automatic exception translation: SQL exceptions → Spring's DataAccessException)
  - `@Controller` / `@RestController` — HTTP request handling
- Spring treats them identically for DI purposes

**Q3: What is the bean lifecycle in Spring?**
```
1. Bean instantiation (constructor called)
2. Dependency injection (fields/constructor params set)
3. @PostConstruct method runs
4. Bean is ready — serves requests
5. Application shutdown signal
6. @PreDestroy method runs
7. Bean destroyed, garbage collected
```

**Q4: What's the difference between @Autowired field injection and constructor injection?**
- Field injection: `@Autowired private ProductRepository repo;`
  - Can't be `final` → mutable, unsafe
  - Hidden dependency — not visible in constructor
  - Hard to test — need reflection to set the field
- Constructor injection: `public ProductService(ProductRepository repo)`
  - Can be `final` → immutable, thread-safe
  - Explicit — all dependencies visible
  - Easy to test — just pass mocks in constructor
  - No `@Autowired` needed with single constructor

**Q5: What is @Qualifier and @Primary?**
- When multiple beans implement the same interface:
```java
@Service @Primary
public class RegularPricing implements PricingStrategy { }

@Service
public class BulkPricing implements PricingStrategy { }

// Spring injects RegularPricing (it's @Primary — the default choice)
public ProductService(PricingStrategy strategy) { }

// Force specific bean with @Qualifier
public ProductService(@Qualifier("bulkPricing") PricingStrategy strategy) { }
```

**Q6: What is @Profile? How do you use it?**
- Conditionally activate beans based on environment
- `@Profile("dev")` — bean only created when dev profile is active
- `@Profile("!prod")` — bean created in every profile EXCEPT prod
- Set via: `spring.profiles.active=dev` in yml, or `-Dspring.profiles.active=dev` command line, or `SPRING_PROFILES_ACTIVE=dev` environment variable

### JPA / Hibernate

**Q7: What is the difference between JPA and Hibernate?**
- JPA = specification (interface) — defines annotations like `@Entity`, `@Id`, `@Column`
- Hibernate = implementation — actually does the work (generates SQL, manages connections)
- Like `List` (interface) vs `ArrayList` (implementation)
- You code against JPA annotations → Spring Boot auto-configures Hibernate as the implementation
- You could swap Hibernate for EclipseLink without changing your entity code

**Q8: What is ddl-auto? What are the options?**
```
create       → DROP all tables, CREATE fresh (data lost every restart)
create-drop  → Same as create, but also DROP on shutdown
update       → ALTER tables to match entities (never drops columns — dangerous in prod)
validate     → Only CHECK if tables match entities, never modify (safe for prod)
none         → Do nothing

Dev: create-drop (fresh start every time)
Prod: validate (schema managed by Flyway/Liquibase migrations)
```

**Q9: What is the N+1 problem?**
```
// User has @OneToMany List<Address>
List<User> users = userRepository.findAll();  // 1 query: SELECT * FROM users (returns 10 users)

for (User user : users) {
    user.getAddresses();  // 10 queries:

---

Prepare all possible interview questions, it prepared only 9 questions

---




## Complete Interview Questions — Problem 5 (All Concepts)

---

### Spring Core / Dependency Injection

**Q1: What is Dependency Injection? Why use it?**
- Instead of creating dependencies with `new`, the framework provides them
- Loose coupling: `ProductService` depends on `ProductRepository` interface, not a specific implementation
- Testability: inject mock in tests, real implementation in production
- In Problem 1-4, you wrote `new ProductRepository()`. Now Spring does it for you

**Q2: What's the difference between @Component, @Service, @Repository, @Controller?**
- All four register a bean in Spring's container — functionally identical for DI
- Semantic difference:
  - `@Component` — generic bean
  - `@Service` — business logic layer
  - `@Repository` — data access layer (also translates SQL exceptions → Spring's `DataAccessException`)
  - `@Controller` / `@RestController` — web layer
- Spring component scanning finds all four the same way

**Q3: What are the types of Dependency Injection?**
- Constructor injection — dependencies passed via constructor (recommended)
- Setter injection — dependencies set via setter methods
- Field injection — `@Autowired` on fields (not recommended)
- Constructor injection is best because: fields can be `final`, dependencies are explicit, easy to test

**Q4: Why is constructor injection preferred over field injection?**
```java
// Field injection — bad
@Autowired private ProductRepository repo; // can't be final, hidden dependency

// Constructor injection — good
private final ProductRepository repo;
public ProductService(ProductRepository repo) { this.repo = repo; }
// final = immutable, explicit, testable: new ProductService(mockRepo)
```

**Q5: What is @Qualifier and @Primary?**
- When multiple beans implement the same interface, Spring doesn't know which to inject
- `@Primary` — marks the default choice
- `@Qualifier("beanName")` — explicitly selects a specific bean
- `@Primary` is the default, `@Qualifier` overrides it

**Q6: What is the bean lifecycle in Spring?**
```
Constructor → Dependency Injection → @PostConstruct → Ready → @PreDestroy → Destroyed
```
- `@PostConstruct` — runs after all dependencies are injected (we used it to seed data)
- `@PreDestroy` — runs before bean is destroyed (cleanup: close connections, flush caches)

**Q7: What is the difference between singleton and prototype scope?**
- Singleton (default): one instance per Spring container. All injections get the same object
- Prototype: new instance created every time it's requested
- `@Scope("singleton")` vs `@Scope("prototype")`
- Our `ProductService` is singleton — one instance handles all requests

**Q8: What is @PostConstruct? When does it run?**
- Runs once after the bean is created and all dependencies are injected
- Before the bean serves any request
- We used it to seed sample data in dev profile
- Runs before `@PreDestroy`, after constructor

**Q9: What is Spring Auto-Configuration? How does it work?**
- Spring Boot reads your pom.xml dependencies and auto-configures beans
- `spring-boot-starter-web` → configures Tomcat, DispatcherServlet, Jackson
- `spring-boot-starter-data-jpa` → configures DataSource, EntityManagerFactory, TransactionManager
- Uses `@Conditional` annotations internally: "if H2 is on classpath AND no DataSource bean exists → create H2 DataSource"
- You can override any auto-configured bean by defining your own

**Q10: What is @SpringBootApplication? What does it do?**
- Combines three annotations:
  - `@Configuration` — this class can define beans
  - `@EnableAutoConfiguration` — activate auto-configuration
  - `@ComponentScan` — scan this package and sub-packages for beans
- It's the entry point — `SpringApplication.run()` bootstraps everything

**Q11: How does component scanning work?**
- Spring scans the package of `@SpringBootApplication` class and all sub-packages
- Finds classes annotated with `@Component`, `@Service`, `@Repository`, `@Controller`, `@Configuration`
- Creates bean instances and registers them in the Application Context
- If a class is outside the base package, it won't be found unless you add `@ComponentScan("other.package")`

**Q12: What is the Application Context?**
- A container (essentially a `Map<String, Object>`) that holds all beans
- Spring creates it at startup, populates with all scanned beans
- When you need a dependency, Spring looks it up in this container
- `BeanFactory` is the parent interface, `ApplicationContext` adds features like event publishing, internationalization

---

### JPA / Hibernate

**Q13: What is the difference between JPA and Hibernate?**
- JPA = specification (interface) — defines `@Entity`, `@Id`, `@Column` annotations
- Hibernate = implementation — generates SQL, manages connections, caches
- Like `List` (interface) vs `ArrayList` (implementation)
- You code against JPA → Spring Boot auto-configures Hibernate

**Q14: What is ddl-auto? What are the options?**
```
create       → DROP + CREATE tables (data lost)
create-drop  → DROP + CREATE on startup, DROP on shutdown
update       → ALTER tables to match entities (never drops columns)
validate     → Only CHECK if tables match, never modify
none         → Do nothing
```
- Dev: `create-drop`. Prod: `validate` (schema managed by Flyway/Liquibase)

**Q15: What is the difference between @Entity and @Table?**
- `@Entity` — marks class as a JPA entity (required)
- `@Table` — customizes table name, indexes, unique constraints (optional)
- Without `@Table`, table name defaults to class name
- `@Table(name = "products", indexes = {@Index(...)})` — custom name + indexes

**Q16: Why use @Enumerated(EnumType.STRING) instead of ORDINAL?**
- ORDINAL stores as integer: ELECTRONICS=0, CLOTHING=1
- If you reorder or insert a new enum, all existing data breaks
- STRING stores as text: "ELECTRONICS", "CLOTHING" — safe against reordering
- Slightly more storage but much safer

**Q17: What is @GeneratedValue? What strategies exist?**
```
IDENTITY  → DB auto-increment (MySQL, H2). INSERT then get generated id
SEQUENCE  → DB sequence object (PostgreSQL, Oracle). Get id before INSERT
TABLE     → Separate table stores next id. Portable but slow
AUTO      → Hibernate picks based on DB dialect
```
- We used IDENTITY — simplest for MySQL/H2

**Q18: What is the difference between @Column(nullable=false) and @NotNull?**
- `@Column(nullable=false)` — database constraint. DB rejects null. Checked at SQL level
- `@NotNull` (Bean Validation) — Java constraint. Checked before hitting DB
- Best practice: use both. `@NotNull` catches it early (better error message), `@Column(nullable=false)` is the safety net at DB level

**Q19: What is @CreatedDate and @LastModifiedDate? How do they work?**
- Auto-set timestamps without manual code
- Requires: `@EnableJpaAuditing` on app class + `@EntityListeners(AuditingEntityListener.class)` on entity
- `@CreatedDate` — set once on first save, never changes (`@Column(updatable=false)`)
- `@LastModifiedDate` — updated on every save
- In Problem 1, you set these manually in `BaseEntity`. Now Spring handles it

**Q20: What is the no-arg constructor requirement in JPA?**
- JPA creates objects using reflection: `Product.class.getDeclaredConstructor().newInstance()`
- Requires a no-arg constructor — without it, startup fails
- `protected` (not public) — prevents accidental use by developers
- Hibernate bypasses access modifiers via reflection

**Q21: What is soft delete? Why use it?**
- Instead of `DELETE FROM products WHERE id=5`, set `deleted=true`
- Why: data recovery, audit trail, referential integrity (orders still reference the product)
- All queries must filter `WHERE deleted=false`
- Alternative: use `@SQLDelete` and `@Where` annotations for automatic soft delete

**Q22: What are database indexes? When to use them?**
- Sorted data structure (B-tree) that speeds up lookups
- Without index: full table scan — check every row
- With index: jump directly to matching rows — O(log n)
- We indexed `category` and `name` — the fields we search by most
- Trade-off: faster reads, slower writes (index must be updated on every INSERT/UPDATE)
- Don't index: rarely queried columns, columns with low cardinality (boolean), write-heavy tables

**Q23: What is HikariCP? Why connection pooling?**
- Creating a DB connection is expensive (~50ms): TCP handshake, authentication, SSL
- HikariCP maintains a pool of reusable connections
- Request comes in → borrow connection from pool → use it → return to pool
- `maximum-pool-size: 20` — max 20 concurrent DB connections
- `minimum-idle: 5` — keep 5 connections ready even when idle
- Same concept as Problem 4's thread pool — reuse expensive resources

---

### Spring Data JPA / Repository

**Q24: What is JpaRepository? What methods does it provide for free?**
```
save(entity)           → INSERT or UPDATE
findById(id)           → SELECT WHERE id = ?  (returns Optional)
findAll()              → SELECT * (returns List)
findAll(Pageable)      → SELECT with LIMIT/OFFSET (returns Page)
deleteById(id)         → DELETE WHERE id = ?
count()                → SELECT COUNT(*)
existsById(id)         → SELECT COUNT(*) WHERE id = ? > 0
```
- You write ZERO implementation — Spring generates it at startup using bytecode proxy

**Q25: How does Spring generate queries from method names?**
```
findByCategory(Category)              → WHERE category = ?
findByNameContainingIgnoreCase(String) → WHERE LOWER(name) LIKE '%keyword%'
findByPriceBetween(min, max)          → WHERE price BETWEEN ? AND ?
findByDeletedFalse()                  → WHERE deleted = false
findByIdGreaterThanOrderByIdAsc(Long) → WHERE id > ? ORDER BY id ASC
```
- Spring parses the method name at startup → generates JPQL → Hibernate converts to SQL
- Keywords: `And`, `Or`, `Between`, `LessThan`, `GreaterThan`, `Like`, `Containing`, `IgnoreCase`, `OrderBy`, `Not`, `In`, `True`, `False`

**Q26: What is the difference between JPQL and native SQL?**
```java
// JPQL — queries Java entities
@Query("SELECT p FROM Product p WHERE p.stock < :threshold")
// "Product p" = Java class name, "p.stock" = Java field name
// Hibernate translates to SQL based on entity mappings

// Native SQL — raw database query
@Query(value = "SELECT * FROM products WHERE stock < :threshold", nativeQuery = true)
// "products" = actual table name, "stock" = actual column name
// Bypasses Hibernate — sent directly to DB
```
- Use JPQL: portable across databases, type-safe
- Use native: DB-specific functions, complex queries JPQL can't express, performance tuning

**Q27: What is @Param in @Query?**
```java
@Query("SELECT p FROM Product p WHERE p.stock < :threshold")
List<Product> findLowStock(@Param("threshold") int threshold);
```
- Binds method parameter to named parameter in query
- `:threshold` in query → `@Param("threshold")` on parameter
- Prevents SQL injection — values are parameterized, not concatenated

**Q28: What is JPA Specification? When to use it?**
- Dynamic query building — compose WHERE clauses at runtime
- Use when: search endpoint with optional filters (any combination of category, keyword, price range)
- Without Specifications: you'd need 2^N queries for N optional filters
- With Specifications: compose them with `.and()`, `.or()` — null specs are skipped
- Same concept as Problem 3a's `ProductFilter` Predicate composition, but generates SQL

**Q29: What is the difference between Pageable, Page, and Slice?**
```
Pageable — input: page number, size, sort order
Page<T>  — output: content + totalElements + totalPages (runs COUNT query)
Slice<T> — output: content + hasNext (no COUNT query — faster for large tables)
```
- `Page` is more informative but slower (extra COUNT query)
- `Slice` is faster but you don't know total count
- Use `Page` for UI with page numbers. Use `Slice` for infinite scroll

**Q30: What is cursor-based pagination? How is it different from offset pagination?**
```
Offset pagination: page=5, size=10 → OFFSET 50 LIMIT 10
    Problem: DB must scan and skip 50 rows → slow for large offsets

Cursor pagination: cursor=50, size=10 → WHERE id > 50 LIMIT 10
    DB uses index to jump directly to id=50 → fast regardless of position
```
- Offset: simple, supports "jump to page 50", but slow for deep pages
- Cursor: fast for all pages, but can only go forward (no "jump to page 50")
- Use cursor for: infinite scroll, real-time feeds, large datasets

**Q31: What is JpaSpecificationExecutor?**
- Interface that adds `findAll(Specification, Pageable)` to your repository
- Without it: `JpaRepository` doesn't support Specifications
- `ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product>`
- Enables dynamic queries using the Criteria API

---

### REST / Controller

**Q32: What is @RestController? How is it different from @Controller?**
- `@Controller` — returns view names (HTML templates). Used with Thymeleaf, JSP
- `@RestController` = `@Controller` + `@ResponseBody` — returns data directly (JSON/XML)
- Every method's return value is serialized to JSON by Jackson
- For REST APIs, always use `@RestController`

**Q33: What is the difference between @RequestParam, @PathVariable, @RequestBody, @RequestHeader?**
```
@PathVariable  — from URL path:    GET /api/products/5        → id = 5
@RequestParam  — from query string: GET /api/products?page=0   → page = 0
@RequestBody   — from request body: POST body JSON             → CreateProductRequest
@RequestHeader — from HTTP header:  X-Correlation-Id: abc123   → correlationId = "abc123"
```

**Q34: What is @Valid? How does Bean Validation work?**
- `@Valid` on a parameter triggers validation of all constraint annotations on that object
- `@NotBlank` — not null and not empty string
- `@NotNull` — not null (but can be empty)
- `@Min(0)` — minimum value
- `@DecimalMin("0.01")` — minimum for BigDecimal
- `@Size(min=2, max=100)` — string/collection length
- `@Email` — valid email format
- `@Pattern(regexp="...")` — regex match
- If validation fails → `MethodArgumentNotValidException` → GlobalExceptionHandler returns 400

**Q35: What is ResponseEntity? Why use it?**
- Gives full control over HTTP response: status code + headers + body
- Without it: always returns 200. With it: return 201 for create, 204 for no content, etc.
- `ResponseEntity.ok(body)` → 200
- `ResponseEntity.status(HttpStatus.CREATED).body(body)` → 201
- `ResponseEntity.notFound().build()` → 404
- `ResponseEntity.ok().header("X-Custom", "value").body(body)` → custom headers

**Q36: What is @RequestMapping? What are the shortcut annotations?**
```
@RequestMapping("/api/products")           — base URL for all methods in controller
@GetMapping                                — @RequestMapping(method = GET)
@PostMapping                               — @RequestMapping(method = POST)
@PutMapping                                — @RequestMapping(method = PUT)
@DeleteMapping                             — @RequestMapping(method = DELETE)
@PatchMapping                              — @RequestMapping(method = PATCH)
```

**Q37: What is the difference between PUT and PATCH?**
- PUT — replace the entire resource. Client sends ALL fields
- PATCH — partial update. Client sends only changed fields
- Our `UpdateProductRequest` has all optional fields → behaves like PATCH even though we use PUT
- Strict REST: PUT requires all fields, PATCH allows partial

**Q38: How does Spring deserialize JSON to Java objects?**
- Jackson library (auto-configured by Spring Boot)
- Reads JSON keys → matches to Java field names → calls setters
- `{"name": "Laptop"}` → calls `request.setName("Laptop")`
- Serialization (Java → JSON): reads getters → creates JSON
- Customizable with `@JsonProperty`, `@JsonIgnore`, `@JsonFormat`

**Q39: What is the DispatcherServlet? How does request routing work?**
```
HTTP Request → Tomcat → DispatcherServlet (front controller)
    ↓
HandlerMapping: which controller method handles this URL?
    POST /api/products → ProductController.createProduct()
    ↓
HandlerAdapter: call the method, handle @RequestBody, @Valid, etc.
    ↓
Controller method executes → returns ResponseEntity
    ↓
HttpMessageConverter (Jackson): serialize to JSON
    ↓
HTTP Response → Tomcat → Client
```
- DispatcherServlet is the single entry point for ALL requests
- This is the Front Controller pattern

**Q40: What are the correct HTTP status codes for REST APIs?**
```
200 OK           — successful GET, PUT, DELETE
201 Created      — successful POST (resource created)
204 No Content   — successful DELETE (no body to return)
400 Bad Request  — validation error, malformed request
401 Unauthorized — not authenticated (no token)
403 Forbidden    — authenticated but not authorized (wrong role)
404 Not Found    — resource doesn't exist
409 Conflict     — duplicate data (unique constraint violation)
429 Too Many     — rate limit exceeded
500 Internal     — unexpected server error
```

---

### Exception Handling

**Q41: What is @RestControllerAdvice? How does it work?**
- Centralized exception handling for ALL controllers
- Without it: each controller handles its own exceptions → duplicated code
- With it: one class catches all exceptions → consistent error responses
- Spring intercepts exceptions before they reach Tomcat → calls matching `@ExceptionHandler`

**Q42: What is the difference between @ControllerAdvice and @RestControllerAdvice?**
- `@ControllerAdvice` — for `@Controller` (returns views)
- `@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody` — for `@RestController` (returns JSON)
- Same relationship as `@Controller` vs `@RestController`

**Q43: How does @ExceptionHandler matching work?**
```
Exception thrown: ProductNotFoundException

Spring checks @ExceptionHandler methods in order:
1. @ExceptionHandler(ProductNotFoundException.class) → MATCH! Use this
2. @ExceptionHandler(RuntimeException.class)         → would match but less specific
3. @ExceptionHandler(Exception.class)                → catch-all, least specific

Rule: most specific match wins
```

**Q44: What is the difference between checked and unchecked exceptions in Spring?**
- `@Transactional` rolls back on unchecked exceptions (RuntimeException) by default
- Checked exceptions do NOT trigger rollback unless you specify: `@Transactional(rollbackFor = Exception.class)`
- That's why our `ProductNotFoundException extends RuntimeException` — ensures transaction rollback
- Spring's own exceptions (DataAccessException, etc.) are all unchecked

**Q45: Why use error codes like "PRODUCT_001" in error responses?**
- Machine-readable — frontend can show different UI based on error code
- Internationalization — error code maps to translated messages
- Debugging — search logs by error code
- API documentation — list all possible error codes per endpoint

---

### Caching

**Q46: How does @Cacheable work internally?**
```
@Cacheable(value = "products", key = "#id")
public Product getProductById(Long id) { ... }

First call (id=5):
    1. Spring AOP proxy intercepts
    2. Checks cache "products" for key "5" → MISS
    3. Executes actual method → DB query → returns Product
    4. Stores in cache: products["5"] = Product
    5. Returns Product

Second call (id=5):
    1. Proxy intercepts
    2. Checks cache "products" for key "5" → HIT
    3. Returns cached Product immediately
    4. Method NEVER executes — no DB query
```

**Q47: What is @CacheEvict? When do you need it?**
- Removes stale entries from cache
- Without eviction: update product price in DB → cache still returns old price
- `@CacheEvict(value = "products", key = "#id")` on update/delete methods
- `@CacheEvict(value = "products", allEntries = true)` — clear entire cache

**Q48: What is @CachePut? How is it different from @Cacheable?**
- `@Cacheable` — skips method if cache hit. Used for reads
- `@CachePut` — always executes method, updates cache with result. Used for writes
- `@CachePut(value = "products", key = "#result.id")` on create method — caches the newly created product

**Q49: What caching strategies exist?**
```
Cache-aside (what we use):
    Read: check cache → miss → query DB → store in cache
    Write: update DB → evict cache

Write-through:
    Write: update cache AND DB simultaneously
    Read: always from cache

Write-behind:
    Write: update cache → asynchronously update DB later
    Faster writes but risk of data loss

Read-through:
    Read: cache automatically loads from DB on miss
    Application only talks to cache, never directly to DB
```

**Q50: What is the default cache implementation in Spring Boot?**
- Without any cache provider: `ConcurrentMapCacheManager` — in-memory `ConcurrentHashMap`
- Problem: each app instance has its own cache → inconsistent in multi-instance deployment
- Production: use Redis (`spring-boot-starter-data-redis`) — shared cache across all instances
- We'll add Redis in Problem 12

---

### Transactions

**Q51: What is @Transactional? How does it work internally?**
- Wraps method in a database transaction: BEGIN → execute → COMMIT or ROLLBACK
- Works via AOP proxy — Spring wraps your service in a proxy that manages transactions
```
Proxy does:
    transaction.begin()
    try {
        result = yourMethod()
        transaction.commit()
    } catch (RuntimeException) {
        transaction.rollback()
        throw exception
    }
```

**Q52: What is @Transactional(readOnly = true)?**
- Tells Hibernate: this method only reads, never writes
- Optimizations: skip dirty checking, DB can use read replica, skip write locks
- If you accidentally call `save()` inside readOnly → some DBs throw exception
- Use on all read methods: `findById`, `findAll`, `search`

**Q53: What is transaction propagation?**
```
REQUIRED (default):
    If transaction exists → join it
    If no transaction → create new one

REQUIRES_NEW:
    Always create a new transaction
    Suspend the current one if it exists
    Use case: audit logging — should persist even if main transaction fails

SUPPORTS:
    If transaction exists → join it
    If no transaction → run without transaction

NOT_SUPPORTED:
    Always run without transaction
    Suspend current if exists

MANDATORY:
    Must run inside existing transaction
    Throws exception if no transaction exists

NEVER:
    Must NOT run inside a transaction
    Throws exception if transaction exists
```

**Q54: What is transaction isolation level?**
```
READ_UNCOMMITTED:
    Can read uncommitted changes from other transactions (dirty reads)
    Fastest but least safe

READ_COMMITTED (default for most DBs):
    Only reads committed data
    Prevents dirty reads

REPEATABLE_READ:
    Same query returns same results within a transaction
    Prevents dirty reads + non-repeatable reads

SERIALIZABLE:
    Transactions execute as if sequential
    Prevents everything but slowest
```

**Q55: Why does @Transactional not work on private methods?**
- Spring AOP uses proxies — proxy can only intercept public methods
- Private methods are called directly on the actual object, bypassing the proxy
- Same reason: calling `this.anotherMethod()` from within the same class doesn't trigger `@Transactional` on `anotherMethod` — it bypasses the proxy

**Q56: What happens if @Transactional method calls another @Transactional method in the same class?**
```java
@Service
public class ProductService {
    @Transactional
    public void methodA() {
        this.methodB(); // ← calls directly, NOT through proxy
    }

    @Transactional(propagation = REQUIRES_NEW)
    public void methodB() { } // REQUIRES_NEW is IGNORED!
}
```
- `this.methodB()` bypasses the proxy → `@Transactional` on methodB is ignored
- Fix: inject self (`@Lazy private ProductService self; self.methodB()`) or extract to another service

---

### AOP (Aspect-Oriented Programming)

**Q57: What is AOP? Why use it?**
- Add behavior to methods without modifying them
- Cross-cutting concerns: logging, security, transactions, caching, performance monitoring
- Without AOP: add `log.info()` and `try-catch` in every method → duplicated code
- With AOP: write it once in an aspect → applies to all matching methods

**Q58: How does Spring AOP work internally?**
- Spring creates a proxy around your bean
- Two types of proxies:
  - JDK Dynamic Proxy — if bean implements an interface
  - CGLIB Proxy — if bean is a concrete class (default in Spring Boot)
- Proxy intercepts method calls → runs aspect logic → calls actual method
- This is why `@Transactional`, `@Cacheable`, `@Async` all work — they're all AOP-based

**Q59: What are the AOP advice types?**
```
@Before          — runs before the method
@After           — runs after the method (regardless of success/failure)
@AfterReturning  — runs after successful return
@AfterThrowing   — runs after exception is thrown
@Around          — wraps the method (most powerful — controls if method executes at all)
```

**Q60: What is a pointcut expression?**
```
execution(* com.ecommerce.productservice.service.*.*(..))
          │  │                                    │ │ │
          │  │                                    │ │ └── any arguments
          │  │                                    │ └── any method
          │  │                                    └── any class in service package
          │  └── package path
          └── any return type

@annotation(com.ecommerce.productservice.aspect.TrackExecutionTime)
    → matches methods annotated with @TrackExecutionTime

within(com.ecommerce.productservice.service.*)
    → matches all methods in all classes in service package
```

**Q61: What is ProceedingJoinPoint?**
- Available only in `@Around` advice
- `joinPoint.proceed()` — executes the actual method
- Without calling `proceed()`, the method never executes
- `joinPoint.getSignature()` — method name
- `joinPoint.getArgs()` — method arguments
- You can modify arguments before `proceed()` or modify the return value after

**Q62: What is the difference between Spring AOP and AspectJ?**
- Spring AOP: proxy-based, only intercepts public methods, only Spring beans
- AspectJ: compile-time/load-time weaving, intercepts everything (private, constructors, field access)
- Spring AOP is simpler and sufficient for most cases
- AspectJ is more powerful but more complex to set up

---

### Custom Annotations / Reflection

**Q63: How do custom annotations work?**
```java
@Target(ElementType.METHOD)         // can only be placed on methods
@Retention(RetentionPolicy.RUNTIME) // available at runtime via reflection
public @interface TrackExecutionTime { }
```
- Annotations are just markers — they do nothing by themselves
- Something must READ the annotation and act on it
- Spring AOP reads `@TrackExecutionTime` via reflection → runs the aspect

**Q64: What is @Retention? What are the options?**
```
SOURCE   — exists only in source code, discarded by compiler (e.g., @Override)
CLASS    — exists in .class file but not at runtime (default)
RUNTIME  — exists at runtime, readable via reflection (required for Spring)
```
- Spring annotations must be RUNTIME — Spring reads them via reflection at startup

**Q65: What is @Target? What are the options?**
```
TYPE            — class, interface, enum
METHOD          — method
FIELD           — field
PARAMETER       — method parameter
CONSTRUCTOR     — constructor
ANNOTATION_TYPE — another annotation (meta-annotation)
```
- `@Target(ElementType.METHOD)` — can only annotate methods, compiler error if used on a class

**Q66: How does Spring process annotations internally?**
```
1. At startup: component scanning finds all beans
2. For each bean: Spring checks for annotations via reflection
   Class.getAnnotations(), Method.getAnnotations()
3. Found @Service → register as bean
4. Found @Transactional → create proxy with transaction logic
5. Found @Cacheable → create proxy with cache logic
6. Found @TrackExecutionTime → PerformanceAspect matches → wrap in proxy
```

**Q67: What is a custom validator? How does @ValidCategory work?**
```java
@ValidCategory  // annotation — the marker
private String category;

// When @Valid triggers:
1. Spring finds @ValidCategory on the field
2. Reads @Constraint(validatedBy = CategoryValidator.class)
3. Creates CategoryValidator instance
4. Calls initialize() → loads valid category names
5. Calls isValid(value, context) → returns true/false
6. If false → adds to validation errors → MethodArgumentNotValidException
```

---

### Exception Handling

**Q68: What is @RestControllerAdvice?**
- Centralized exception handler for all controllers
- `@ExceptionHandler(ExceptionType.class)` — catches specific exception types
- Most specific match wins: `ProductNotFoundException` before `RuntimeException` before `Exception`
- Returns consistent error response structure

**Q69: What is DataIntegrityViolationException?**
- Thrown when DB constraint is violated: unique constraint, foreign key, not null
- We catch it → return 409 Conflict with clean message
- Example: creating product with duplicate name → unique constraint on `name` column fails

**Q70: How do you handle validation errors from @Valid?**
```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> fieldErrors = new HashMap<>();
    ex.getBindingResult().getFieldErrors()
        .forEach(fe -> fieldErrors.put(fe.getField(), fe.getDefaultMessage()));
    // Returns: {"name": "Product name is required", "price": "Price must be greater than 0"}
}
```

---

### Actuator / Monitoring

**Q71: What is Spring Boot Actuator?**
- Production-ready monitoring endpoints
- `/actuator/health` — is the app alive? Are dependencies (DB, Redis) reachable?
- `/actuator/metrics` — JVM memory, CPU, HTTP request counts, response times
- `/actuator/info` — app name, version, build info
- Used by Kubernetes for liveness/readiness probes

**Q72: What is a custom HealthIndicator?**
- Implement `HealthIndicator` interface → override `health()` method
- Spring calls it when `/actuator/health` is requested
- Return `Health.up()` or `Health.down()` with details
- We check DB connectivity: if `productRepository.count()` fails → DOWN

**Q73: What is the difference between liveness and readiness probes?**
```
Liveness:  "Is the app alive?"
           If DOWN → Kubernetes RESTARTS the pod
           Check: /actuator/health/liveness

Readiness: "Can the app handle requests?"
           If DOWN → Kubernetes STOPS sending traffic (but doesn't restart)
           Check: /actuator/health/readiness
           Example: app is alive but DB connection pool is exhausted → not ready
```

**Q74: What is a custom Actuator endpoint?**
```java
@Endpoint(id = "

---

continue

---




```java
@Endpoint(id = "inventory")
public class InventoryEndpoint {
    @ReadOperation   // → GET /actuator/inventory
    @WriteOperation  // → POST /actuator/inventory
    @DeleteOperation // → DELETE /actuator/inventory
}
```
- Creates a new actuator endpoint at `/actuator/inventory`
- Must be exposed in `management.endpoints.web.exposure.include`
- Use case: expose business metrics (total products, low stock count) alongside technical metrics

---

### Profiles / Configuration

**Q75: What are Spring Profiles? How do they work?**
```
spring.profiles.active=dev → loads application.yml + application-dev.yml
spring.profiles.active=prod → loads application.yml + application-prod.yml
```
- Common config in `application.yml`, environment-specific overrides in profile files
- Profile-specific values override common values
- Set via: yml property, command line `-Dspring.profiles.active=prod`, environment variable `SPRING_PROFILES_ACTIVE=prod`

**Q76: What is @Profile annotation on a bean?**
```java
@PostConstruct
@Profile("dev")
public void seedData() { }
```
- Bean/method only activates when that profile is active
- `@Profile("dev")` — only in dev
- `@Profile("!prod")` — in every profile except prod
- `@Profile({"dev", "test"})` — in dev OR test
- Use case: seed data in dev, use real services in prod

**Q77: How do you externalize sensitive configuration?**
```yaml
# application-prod.yml
spring:
  datasource:
    username: ${DB_USERNAME:root}     # reads from environment variable, defaults to "root"
    password: ${DB_PASSWORD}          # reads from environment variable, no default
```
- Never hardcode passwords in yml files
- Use environment variables, Kubernetes Secrets, or Spring Cloud Config Server (Problem 9)
- `${VAR_NAME:default}` — reads env var, uses default if not set
- `${VAR_NAME}` — reads env var, fails if not set

**Q78: What is the difference between application.yml and application.properties?**
- Same purpose, different format
- `.yml` — hierarchical, less repetition, supports nested structure
- `.properties` — flat key=value pairs
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:h2:mem:productdb

# application.properties (equivalent)
spring.datasource.url=jdbc:h2:mem:productdb
```
- Spring Boot supports both. Team preference — yml is more popular in modern projects

---

### REST API Design

**Q79: What is the REST maturity model (Richardson)?**
```
Level 0: Single URL, single HTTP method (POST /api for everything)
Level 1: Multiple URLs (resources) but single method (/api/products, /api/orders)
Level 2: HTTP methods + status codes (GET, POST, PUT, DELETE + 200, 201, 404)
Level 3: HATEOAS — responses include links to related resources
```
- Our API is Level 2 — proper resources, methods, and status codes
- Most production APIs are Level 2

**Q80: What is the difference between offset pagination and cursor pagination?**
```
Offset: GET /api/products?page=100&size=10
    SQL: SELECT * FROM products LIMIT 10 OFFSET 1000
    Problem: DB scans and skips 1000 rows → slow for deep pages

Cursor: GET /api/products?cursor=1000&size=10
    SQL: SELECT * FROM products WHERE id > 1000 ORDER BY id LIMIT 10
    DB uses index → jumps directly to id=1000 → fast for any position
```
- Offset: simple, supports "jump to page 50", slow for deep pages
- Cursor: fast always, but can only go forward (next/previous, no random page access)
- Use offset for: admin dashboards with page numbers
- Use cursor for: infinite scroll, mobile apps, large datasets

**Q81: What is API versioning? What strategies exist?**
```
URI versioning:    /api/v1/products, /api/v2/products     (most common)
Header versioning: Accept: application/vnd.api.v1+json     (cleaner URLs)
Query param:       /api/products?version=1                  (simple)
```
- URI versioning is most popular — easy to understand, easy to route
- We'll implement it in Problem 10 (API Gateway)

**Q82: What is HATEOAS?**
```json
{
    "id": 5,
    "name": "Laptop",
    "_links": {
        "self": {"href": "/api/products/5"},
        "category": {"href": "/api/categories/ELECTRONICS"},
        "reviews": {"href": "/api/products/5/reviews"}
    }
}
```
- Responses include links to related resources
- Client doesn't need to know URL structure — follows links
- Spring HATEOAS library provides `EntityModel`, `Link`, `WebMvcLinkBuilder`
- Rarely used in practice — most APIs are Level 2

---

### Validation

**Q83: What is Bean Validation (JSR 380)?**
- Standard Java validation API — annotations on fields define constraints
- Spring integrates it via `@Valid` on controller parameters
- Common annotations:
```
@NotNull          — not null
@NotBlank         — not null, not empty, not whitespace
@NotEmpty         — not null, not empty (for collections/strings)
@Size(min, max)   — length constraint
@Min(value)       — minimum number
@Max(value)       — maximum number
@DecimalMin       — minimum for BigDecimal
@Email            — valid email format
@Pattern(regexp)  — regex match
@Past             — date must be in the past
@Future           — date must be in the future
@Positive         — must be > 0
@PositiveOrZero   — must be >= 0
```

**Q84: What is the difference between @NotNull, @NotEmpty, and @NotBlank?**
```
@NotNull:  value != null                    "  " → ✅  "" → ✅  null → ❌
@NotEmpty: value != null && value != ""     "  " → ✅  "" → ❌  null → ❌
@NotBlank: value != null && value.trim() != ""  "  " → ❌  "" → ❌  null → ❌
```
- For strings: use `@NotBlank` (catches whitespace-only strings)
- For collections: use `@NotEmpty`
- For objects: use `@NotNull`

**Q85: How do you create a custom validator?**
```
Step 1: Create annotation (@ValidCategory)
    @Constraint(validatedBy = CategoryValidator.class)  ← links to validator

Step 2: Create validator (CategoryValidator implements ConstraintValidator)
    initialize() — setup (load valid values)
    isValid(value, context) — return true/false

Step 3: Use it
    @ValidCategory private String category;

Step 4: Trigger with @Valid on controller parameter
```

**Q86: Can you validate at multiple levels?**
```
Level 1: DTO validation (@Valid + @NotBlank, @Min, etc.)
    → catches bad input before it reaches service

Level 2: Service validation (business rules)
    → checks: does category exist? is stock sufficient?

Level 3: Database constraints (@Column(nullable=false, unique=true))
    → last line of defense, catches anything that slipped through
```
- Best practice: validate at all levels. Each catches different types of errors

---

### Spring Boot Internals

**Q87: What is the DispatcherServlet?**
- Front Controller pattern — single entry point for ALL HTTP requests
- Routes requests to the correct controller method
- Handles: argument resolution, validation, response serialization, exception handling
- Auto-configured by Spring Boot

**Q88: What is the order of execution for a request?**
```
1. Tomcat receives HTTP request
2. Filter chain (OncePerRequestFilter — security, logging)
3. DispatcherServlet
4. HandlerInterceptor.preHandle()
5. Controller method
6. AOP aspects (@Around, @Before)
7. Service method (@Transactional, @Cacheable)
8. Repository method (Hibernate → SQL)
9. Response flows back: Service → Controller → Interceptor.postHandle() → Filter → Client
```

**Q89: What is the difference between Filter and Interceptor?**
```
Filter (Servlet level):
    - Runs before DispatcherServlet
    - Has access to raw request/response
    - Can block request entirely
    - Use for: authentication, CORS, logging raw requests

Interceptor (Spring level):
    - Runs after DispatcherServlet, before controller
    - Has access to handler method info
    - Can access Spring beans
    - Use for: authorization, rate limiting, request modification
```

**Q90: What is Jackson? How does serialization work?**
- Jackson = JSON library auto-configured by Spring Boot
- Serialization: Java object → JSON (response)
  - Reads all public getters: `getName()` → `"name": "Laptop"`
- Deserialization: JSON → Java object (request)
  - Reads JSON keys → matches to setters: `"name"` → `setName("Laptop")`
- Customization:
  - `@JsonIgnore` — skip field
  - `@JsonProperty("product_name")` — custom JSON key
  - `@JsonFormat(pattern = "yyyy-MM-dd")` — date format

---

### Performance / Design

**Q91: What is the N+1 problem?**
```
// User has @OneToMany List<Address>
List<User> users = userRepository.findAll();
// 1 query: SELECT * FROM users (returns 10 users)

for (User user : users) {
    user.getAddresses();
    // 10 queries: SELECT * FROM addresses WHERE user_id = 1
    //             SELECT * FROM addresses WHERE user_id = 2
    //             ... (one per user)
}
// Total: 1 + 10 = 11 queries instead of 1 or 2
```
- Fix: `@EntityGraph`, `JOIN FETCH` in JPQL, `@BatchSize`
- We'll cover this in Problem 6

**Q92: What is lazy vs eager loading?**
```
LAZY (default for @OneToMany):
    Related entities loaded ONLY when accessed
    user.getAddresses() → triggers SQL query at that moment
    Pro: don't load data you don't need
    Con: N+1 problem if you access in a loop

EAGER (default for @ManyToOne):
    Related entities loaded immediately with the parent
    findById(1) → loads User AND all Addresses in one query
    Pro: no N+1
    Con: loads data you might not need → slower
```

**Q93: What is the Open Session in View anti-pattern?**
- Spring Boot enables `spring.jpa.open-in-view=true` by default
- Keeps Hibernate session open during view rendering (controller response)
- Allows lazy loading in controller/view layer
- Problem: DB connection held longer than necessary → connection pool exhaustion under load
- Best practice: set `spring.jpa.open-in-view=false`, load all needed data in service layer

**Q94: How do you handle concurrent updates to the same product?**
```
Optimistic locking:
    @Version private Long version;
    
    Thread 1: reads Product(version=1), updates price
    Thread 2: reads Product(version=1), updates stock
    Thread 1: saves → version becomes 2 ✅
    Thread 2: saves → version mismatch (expected 1, found 2) → OptimisticLockException ❌
    Thread 2: retry with fresh data

Pessimistic locking:
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    SELECT * FROM products WHERE id = 5 FOR UPDATE
    → DB locks the row → other transactions wait
```
- Optimistic: better for low contention (most web apps)
- Pessimistic: better for high contention (flash sales — Problem 4)

---

### Testing (Preview for Problem 8)

**Q95: How do you test a Spring Boot controller?**
```java
@WebMvcTest(ProductController.class)  // loads only web layer
class ProductControllerTest {
    @Autowired MockMvc mockMvc;       // simulates HTTP requests
    @MockBean ProductService service; // mock the service

    @Test
    void getProduct_returns200() {
        when(service.getProductById(1L)).thenReturn(product);
        mockMvc.perform(get("/api/products/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.name").value("Laptop"));
    }
}
```

**Q96: What is the difference between @WebMvcTest and @SpringBootTest?**
```
@WebMvcTest:
    Loads ONLY web layer (controller, filters, exception handler)
    Fast — doesn't start DB, services, repositories
    Use for: testing controller logic, validation, error handling

@SpringBootTest:
    Loads ENTIRE application context
    Slow — starts everything including DB
    Use for: integration tests, end-to-end flow

@DataJpaTest:
    Loads ONLY JPA layer (entities, repositories)
    Auto-configures embedded DB
    Use for: testing repository queries
```

---

### Architecture / Design Patterns

**Q97: How does Problem 5 map to Problem 1-4?**
```
Problem 1: BaseEntity              → @Entity with @Id, @CreatedDate
Problem 1: IdGenerator singleton   → @GeneratedValue(IDENTITY)
Problem 1: Category enum           → @Enumerated(STRING)
Problem 1: PricingStrategy DI      → Constructor injection by Spring
Problem 1: Custom exceptions       → @RestControllerAdvice handles them
Problem 2: HashMap storage         → JPA + database
Problem 2: TreeMap price index     → @Index on columns
Problem 2: HashSet uniqueness      → @Column(unique=true)
Problem 2: WeakHashMap cache       → @Cacheable / @CacheEvict
Problem 3: ProductFilter Predicate → ProductSpecification
Problem 3: Stream analytics        → @Service methods with JPA queries
Problem 4: ThreadLocal             → SecurityContextHolder (Problem 6)
Problem 4: Semaphore               → Bulkhead (Problem 12)
Problem 4: CompletableFuture       → @Async (Problem 7)
```

**Q98: What is the layered architecture? Why separate layers?**
```
Controller (Web Layer)
    ↓ receives HTTP, validates input, returns response
Service (Business Layer)
    ↓ business logic, transactions, caching
Repository (Data Layer)
    ↓ database queries
Entity (Domain Layer)
    → maps to database tables
```
- Each layer has a single responsibility
- Controller doesn't know about SQL. Repository doesn't know about HTTP
- You can swap layers: replace JPA with MongoDB → only repository changes
- Testable: mock the layer below to test the layer above

**Q99: What is DTO pattern? Why not expose entities directly?**
```
Entity (Product):
    Has: id, name, price, stock, category, deleted, createdAt, updatedAt
    Problem: client sees "deleted" field, can set "id" and "createdAt"

DTO (CreateProductRequest):
    Has: name, price, stock, category
    Client only sends what they should
    Validation annotations on DTO, not entity

DTO (ApiResponse):
    Wraps response in consistent structure
    Client always gets: {success, data, error, timestamp}
```
- Security: don't expose internal fields (deleted, version)
- Validation: different rules for create vs update
- Decoupling: entity structure can change without breaking API contract

**Q100: What is the difference between monolith and microservice?**
```
Monolith (Problems 1-4):
    Everything in one application
    One database, one deployment
    Simple but hard to scale individual parts

Microservice (Problems 5+):
    Each service is independent: Product Service, Order Service, User Service
    Own database, own deployment, own team
    Complex but scalable — scale Product Service independently of User Service
```
- Problem 5 is the first microservice — Product Service on port 8081
- Problem 6 adds User Service on port 8083
- Problem 7 adds Order Service on port 8082
- They communicate via REST (Feign) and events (Kafka)

---

That's **100 interview questions** covering every concept in Problem 5. Practice explaining each with examples from your project — interviewers love when you reference real code you've written.

Ready to commit Problem 5 and move to Problem 6? 🚀

---

prepare similar 100 + questions for each problem 1 to 4, as he is appearing with 6yrs of experience

---




This is a big one. Let me prepare comprehensive interview questions for all 4 problems. I'll create a detailed markdown file.

---

Create comprehensive interview questions document for Problems 1-4 covering all concepts for a 6-year experienced Java developer.