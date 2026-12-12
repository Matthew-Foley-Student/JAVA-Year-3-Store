# CST-339 CLC Milestone 8
## Final Database Design Report

**Student:** Dominick J. Spegnolo
**Instructor:** Bradley Mauger
**Project:** AI Toy Store
**Role:** Database Developer
**Date:** December 12, 2026

## 1. Executive Summary

The final database milestone consolidates the database
architecture, relational design, SQL implementation,
application integration, security verification, regression
testing, and technical documentation developed throughout
the CLC project.

The MySQL database contains 22 relational tables and
23 foreign-key constraints. All eight database regression
test cases were successfully executed.

## 2. Planning and Technical Approach

The database uses MySQL 8.0.46 and InnoDB relational tables.
Spring Boot integrates with the database through Spring JDBC,
JdbcTemplate, data access services, and Spring Security.

The database design separates customer accounts, products,
inventory, shopping carts, orders, promotions, loyalty
programs, customer support, polls, and store events.

## 3. Database Architecture

The final schema contains:

- announcements
- cart_items
- categories
- customer_addresses
- inventory
- loyalty_accounts
- loyalty_transactions
- order_addresses
- order_items
- order_promotions
- orders
- poll_options
- poll_votes
- polls
- product_compatibility
- products
- promo_codes
- shipping_methods
- shopping_carts
- store_events
- support_messages
- users

Primary keys identify records, while foreign keys enforce
relationships between dependent entities.

## 4. Technical Design Decisions

- Relational storage using MySQL and InnoDB.
- Parameterized JDBC queries for database access.
- DECIMAL storage for product pricing.
- Transactional product and inventory operations.
- Unique product SKU identification.
- BCrypt password hashing.
- Role-based access control.
- Separation of presentation, business, and data layers.
- Read-only authenticated product REST endpoints.

## 5. Final Schema Verification

The live database schema was exported on December 12, 2026.
The export contains 22 CREATE TABLE definitions and
23 foreign-key definitions.

All 22 individual DDL scripts match the exported table names.
Full column-level equivalence has not yet been established.

The existing ERD and Workbench model are included as design
artifacts. Their detailed alignment with the final schema
requires final review.

## 6. Application Integration

The tested backend was origin/backend-milestone7,
commit cc20b28.

Spring Boot successfully connected to MySQL using the
database-backed product and user services.

Product creation, retrieval, updates, and deletion were
verified through the application and independently
confirmed using SQL queries.

## 7. Security

Account registration persisted user information in MySQL.
Password storage was verified as consistent with BCrypt.

A temporary administrator role enabled authorized CRUD
testing. The account was subsequently restored to CUSTOMER.

A fresh login confirmed that the customer account could
no longer access administrative product management.

## 8. Regression Testing

All eight database regression test cases passed.

The temporary test product and its inventory record were
removed. All five original products were preserved, each
with its original price and inventory quantity.

No orphaned inventory records remained.

## 9. JavaDoc and Code Review

Maven successfully generated JavaDoc for eight application
packages. The generated documentation was packaged into
a ZIP archive.

The generation process reported 100 warnings. Full JavaDoc
coverage therefore remains an improvement opportunity.

A technical source review was conducted. Formal peer
review acknowledgment remains pending.

## 10. Conclusion

The database contribution demonstrates successful relational
database integration, persistent CRUD operations, security
controls, and regression testing.

The final live schema, verification scripts, technical
documentation, JavaDoc archive, and supporting evidence
are organized within the Milestone 8 directory.

Final integration into the team's submission remains
subject to team coordination.
