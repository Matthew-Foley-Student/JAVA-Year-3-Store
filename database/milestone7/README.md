# CST-339 CLC Milestone 7
## AI Toy Store - Database Implementation and Verification

Author: Dominick J. Spegnolo
Date: December 4, 2026
Responsibility: Database Development
Database Platform: MySQL 8.0.46

## 1. Overview

Milestone 7 extends the AI Toy Store enterprise application
with REST API functionality. The database contribution focuses
on verifying product retrieval, database authentication storage,
referential integrity, query efficiency, and regression testing.

## 2. Completed Database Tasks

- Reviewed the existing 22-table relational database.
- Verified retrieval of all product records.
- Verified retrieval of an individual product by primary key.
- Verified nonexistent product query behavior.
- Verified product indexes and query execution efficiency.
- Verified database authentication storage requirements.
- Verified email uniqueness and default role assignment.
- Executed applicable Milestone 6 database regression tests.
- Confirmed preservation of original product and inventory data.
- Generated database execution evidence.

## 3. Database Architecture

The existing relational schema supports the database requirements
for Milestone 7 without requiring structural modifications.

The products table uses a BIGINT primary key, unique SKU index,
category foreign key, and nonnegative price constraint.

The users table provides a unique email identifier, password hash
storage, user identification, and role assignment.

## 4. Execution Instructions

Execute product_api_verification.sql against the local
ai_toy_store database using MySQL Workbench or the MySQL CLI.

The verification script is read-only.

The Milestone 6 security and CRUD regression scripts are reused
to demonstrate continued database compatibility.

Execute transactional tests only against a development database.

## 5. Verification Results

- Database tables: 22
- Foreign-key column references: 23
- User foreign-key references: 6
- Original products: 5
- Original inventory units: 50
- Invalid product prices: 0
- Duplicate SKU groups: 0
- Orphaned products: 0
- Remaining temporary accounts: 0
- Remaining temporary products: 0
- Product verification checks: 12 of 12 passed
- CRUD regression exit code: 0

## 6. Query Performance

MySQL EXPLAIN confirmed primary-key access for individual
product retrieval. The execution plan reported const access,
the PRIMARY index, and an estimated single row examined.

## 7. Security Considerations

Database authentication storage was verified using a temporary
account and a synthetic BCrypt-formatted password value.

The synthetic value is not a usable authentication credential.
Actual password validation and HTTP Basic authentication require
integrated Spring Security testing.

The username column is nullable and is not uniquely constrained.
Email-based authentication is supported by a unique index.

## 8. Data Preservation

All five original products, original prices, and fifty inventory
units were preserved following transactional regression testing.

Temporary test accounts and products were removed successfully.
Auto-increment counters may advance during transactional testing.

## 9. Evidence

Execution logs are located in the evidence directory.

## 10. Scope and Limitations

This contribution is restricted to database development,
verification, documentation, and testing.

REST controllers, HTTP authentication configuration, Swagger,
application-level testing, and the final screencast remain
team integration responsibilities.

No database schema modifications were required.
No Java application files were modified by this contribution.
