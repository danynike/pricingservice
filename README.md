# Pricing Service – Spring Boot (Java 21) with Hexagonal Architecture
## 📌 Project Description

This project implements a REST service in Spring Boot that allows you to query the final applicable price of a product for a given brand on a specific date, following the rules outlined in the problem statement:

Filter by:

brandId
productId
applicationDate within the range [startDate, endDate]

If multiple prices are active simultaneously, the one with the highest priority is applied.

Returns:

Product ID
Brand ID
Applied Price List
Validity Dates
Final Price
Currency

The service uses an in-memory H2 database initialized with the sample data and exposes a REST endpoint for querying.

It includes unit tests, JPA repository integration tests, and REST endpoint integration tests.

# 🧱 Architecture (Hexagonal / Ports & Adapters)

A hexagonal architecture was implemented to decouple:

Domain / Use Cases
They are independent of Spring, Web, JPA, and the database.

Ports
Interfaces that define what the domain needs:

Input Port: GetApplicablePriceQuery

Output Port: PriceQueryPort

Adapters
Technical implementations:

Adapter IN (REST Controller) → HTTP

Adapter OUT (JPA/H2) → Persistence

# 📐 Conceptual Diagram
[ REST Controller ]
|
v
[ Input Port (GetApplicablePriceQuery) ]
|
v
[ Use Case (GetApplicablePriceUseCase) ]
|
v
[ Output Port (PriceQueryPort) ]
|
v
[ JPA Adapter (H2 / Spring Data JPA) ]

# ✅ Advantages of the approach

The core business does not depend on Spring
Persistence can be changed (H2 → PostgreSQL, MongoDB, external API, cache) without touching the domain
Domain tests are fast and isolated
Architecture ready to grow

## 🧪 Implemented Tests
✔️ Unit Tests (Domain / Use Case)
The GetApplicablePriceUseCase use case is tested
The output port (PriceQueryPort) is mocked
Spring and the database are not started
