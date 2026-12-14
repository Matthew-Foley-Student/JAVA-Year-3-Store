# Milestone 8 - Final Application Implementation

## Project Information

- Project: AI Toy Store
- Course: CST-339 Programming in Java III
- Student: Dominick J. Spegnolo
- Instructor: Bradley Mauger
- Date: December 13, 2026

## Technology Stack

- Java 17
- Spring Boot 2.7.18
- Spring MVC
- Spring Data JPA
- Hibernate 5.6.15
- MySQL 8.0.46
- Thymeleaf and Bootstrap 5
- Maven
- JUnit 5 and MockMvc
- BCrypt password hashing

## Final Implementation

The application implements a layered, object-oriented
architecture integrating a persistent MySQL database
with Spring Boot business services, MVC controllers,
REST endpoints, and Thymeleaf presentation templates.

The database contains 22 verified tables.

## Final Enhancements

- Persistent MySQL user and product services.
- Administrator role-based authorization.
- Public REST product catalog endpoints.
- Dedicated immutable REST response objects.
- Resolution of remaining merge conflicts.
- Improved user interface readability.
- Expanded automated regression testing.
- Generated JavaDoc documentation.
- Executable Spring Boot JAR packaging.

## REST API Design

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/products | Active product catalog |
| GET | /api/products/{id} | Individual product |
| GET | /api/products?sort=price-low | Ascending prices |
| GET | /api/products?sort=price-high | Descending prices |

Missing products return HTTP 404.

The REST controller delegates operations to
ProductServiceInterface and converts persistence
entities into dedicated JSON response objects.

Administrative CRUD operations remain available
through the protected MVC interface.

## Final Verification Results

| Verification | Result |
|---|---|
| Database tables | 22 |
| Java source files compiled | 37 |
| Automated tests executed | 12 |
| Automated tests passed | 12 |
| Automated test failures | 0 |
| Automated test errors | 0 |
| Automated tests skipped | 0 |
| Live verification checks passed | 8 |
| Generated JavaDoc files | 127 |
| Maven packaging | SUCCESS |
| JavaDoc generation | SUCCESS |

## Database Persistence

A successful checkout created an order containing
two AI Robot Cat products.

Inventory decreased from 10 units to 8 units.

The updated inventory was subsequently retrieved
through the live MySQL-backed REST API.

## Authorization

- Unauthenticated users receive a login redirect.
- Authenticated customers receive HTTP 403.
- Administrators can access product management.

## Object-Oriented Design

The application demonstrates encapsulation,
abstraction, polymorphism, dependency injection,
interface-based programming, separation of concerns,
and layered client-server architecture.

## Known Limitations

- REST endpoints are currently read-only.
- Comprehensive CSRF protection remains future work.
- Automated tests use isolated in-memory services.
- Live MySQL verification was performed separately.
- JavaDoc generated successfully with 100 warnings.
- Complete documentation coverage requires review.
- Production cloud deployment has not been verified.

## Conclusion

The final implementation successfully compiled,
passed all twelve automated tests, generated JavaDoc,
and demonstrated persistent database operations
through live functional and REST API verification.
