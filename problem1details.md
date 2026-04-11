1a: Base Infrastructure
Generics

BaseEntity<ID> — the ID type parameter lets subclasses choose their own id type

Product extends BaseEntity<Long>, but could be BaseEntity<String> or BaseEntity<UUID>

Generics provide type safety at compile time — no casting needed

Abstract Class

BaseEntity is abstract — can't do new BaseEntity(), must be extended

Holds shared state (id, createdAt, updatedAt) and behavior (equals, hashCode, toString)

Use abstract class over interface when you need shared fields + methods together

equals/hashCode Contract

If a.equals(b) is true, then a.hashCode() == b.hashCode() must be true

We check: same reference → null/class mismatch → compare id using Objects.equals

getClass() not instanceof — so Product and User with same id are NOT equal

Two different entity types with same id have same hashCode (that's fine — hashCode equality doesn't mean object equality)

toString with StringBuilder

Strings are immutable — every + creates a new String object on the heap

In loops, compiler can't optimize +, so each iteration creates a new StringBuilder + String

StringBuilder maintains one mutable char[] buffer — append modifies it in place

String Pool — literal strings are interned in a special memory area, but runtime concatenation creates objects outside the pool

Singleton Pattern (IdGenerator)

Private constructor — prevents new IdGenerator()

Static final instance — created once when class loads (eager initialization)

Static getInstance() — single access point

AtomicLong — thread-safe counter, getAndIncrement() is atomic (no race conditions)

Why singleton here? One shared counter ensures unique sequential IDs across all entities

1b: Domain Models
Encapsulation

All fields are private — accessed only through getters/setters

Setters update updatedAt — controlled modification with side effects

Order constructor is private — forces Builder usage

Inheritance

Product, User, Order all extend BaseEntity<Long>

They inherit: id, createdAt, updatedAt, equals, hashCode, toString

No code duplication — change BaseEntity once, all entities benefit

Enums

Role — simple enum, just constants (CUSTOMER, ADMIN, SELLER)

Category — enum with fields (displayName, taxRate), constructor, methods

OrderStatus — enum with behavior (canTransitionTo) using EnumSet

EnumSet — backed by bit vector, most efficient Set for enums

Static block in OrderStatus — needed because enum constants can't reference each other during construction (they're created top-to-bottom)

fromString() — returns Optional<Category> instead of null (null-safe API)

BigDecimal vs double

double has floating-point precision issues: 0.1 + 0.2 = 0.30000000000000004

BigDecimal gives exact decimal arithmetic — critical for money

Use BigDecimal.multiply(), .add() — no + or * operators

BigDecimal.valueOf(int) converts primitives to BigDecimal

Builder Pattern (Order)

Problem: Order has many fields, some optional — telescoping constructors get messy

Solution: inner static Builder class with fluent API

Required fields go in Builder constructor (userId)

Optional fields use chainable setters that return this

build() creates the actual Order

Order constructor is private — only Builder can create it

State Machine (OrderStatus)

Each status knows its valid next states via EnumSet

canTransitionTo() — simple contains check

Order.transitionTo() — validates before changing, throws exception if invalid

Prevents illegal jumps like PENDING → SHIPPED

1c: Design Patterns
Strategy Pattern

Problem: different pricing rules for different scenarios

PricingStrategy interface — defines the contract: calculatePrice(Product, int)

3 implementations: RegularPricing, BulkPricing, PremiumUserPricing

PricingContext — holds a strategy reference, delegates calculation

Swap strategies at runtime via setStrategy() — no if/else chains needed

Open/Closed Principle — add new pricing without modifying existing code

Observer Pattern

Problem: when something happens (order placed), multiple things need to react (send email, update stock, log it)

EventListener — functional interface (single method = can use lambdas)

EventPublisher — interface with subscribe() and publish()

InMemoryEventPublisher — uses Map<EventType, List<EventListener>>

EnumMap over HashMap — faster for enum keys (array-backed)

computeIfAbsent() — creates list if absent, then adds listener in one line

Loose coupling — publisher doesn't know what listeners do, listeners don't know about each other

This same pattern becomes Kafka events in Problem 11

Factory Pattern

NotificationFactory.create(EventType) — returns message template based on event type

Static method — no need to instantiate the factory

Centralizes object/message creation logic in one place

Switch statement maps each EventType to its template

1d: Exception Hierarchy
Custom Exception Hierarchy

EcommerceException — abstract, extends RuntimeException

Why RuntimeException (unchecked)? — no forced try/catch everywhere, cleaner code

Why abstract? — should never throw generic EcommerceException, always a specific subclass

super(message) — passes message to RuntimeException so getMessage() works

errorCode field — machine-readable identifier (e.g., "PRODUCT_001") for API responses

Exception Design

Each subclass has a fixed error code — caller only passes the message

Can catch specific (ProductNotFoundException) or broad (EcommerceException)

Error codes follow pattern: DOMAIN_NUMBER (PRODUCT_001, ORDER_001, AUTH_001)

Used in Order.transitionTo() — throws InvalidOrderStateException on invalid transition

Key Java Concepts Summary
Concept	Where Used
Generics	BaseEntity<ID>
Abstract class	BaseEntity, EcommerceException
Encapsulation	All model classes (private fields)
Inheritance	Product, User, Order extend BaseEntity
Enums	Role, Category, OrderStatus, EventType
EnumSet / EnumMap	OrderStatus, InMemoryEventPublisher
Singleton	IdGenerator
Builder	Order.Builder
Strategy	PricingStrategy + implementations
Observer	EventPublisher + InMemoryEventPublisher
Factory	NotificationFactory
Optional	Category.fromString()
BigDecimal	Product price, CartItem subtotal
StringBuilder	BaseEntity.toString()
String immutability	Why StringBuilder over +
AtomicLong	IdGenerator thread safety
Custom exceptions	EcommerceException hierarchy
equals/hashCode contract	BaseEntity